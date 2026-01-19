package com.task.jobscheduler.api;

import com.task.jobscheduler.dao.JobRepository;
import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.model.form.JobForm;
import com.task.jobscheduler.pojo.JobPojo;
import com.task.jobscheduler.pojo.UserPojo;
import com.task.jobscheduler.security.UserContext;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.task.jobscheduler.api.metrics.MetricsService;

@Service
@Slf4j
public class JobService{

    @Autowired
    private JobRepository jobRepository;

    @Autowired(required = false)
    private MetricsService metricsService;

    public JobPojo submitJob(JobForm form) {
        UserPojo user = UserContext.get();
        if (form.getIdempotencyKey() != null) {
            Optional<JobPojo> existing = jobRepository.findByUserIdAndIdempotencyKey(user.getId(),form.getIdempotencyKey());
            if (existing.isPresent()) {
                log.info("Job already exists for idempotencyKey: {}", form);
                return existing.get();
            }
        }

        ZonedDateTime oneMinuteAgo = ZonedDateTime.now().minusMinutes(1);
        long jobsLastMin = jobRepository.countByUserIdAndCreatedAtAfter(user.getId(), oneMinuteAgo);
        if (jobsLastMin >= user.getRateLimitPerMinute()) {
            throw new RuntimeException("Rate limit exceeded");
        }

        Long jobsInProgress = jobRepository.countByUserIdAndStatus(user.getId(), JobStatus.RUNNING);
        if (jobsInProgress >= user.getMaxConcurrentJobs()) {
            throw new RuntimeException("Max concurrent jobs exceeded");
        }
        JobPojo job = new JobPojo();
        job.setUserId(user.getId());
        job.setPayload(form.getPayload());
        job.setIdempotencyKey(form.getIdempotencyKey());
        job.setStatus(JobStatus.PENDING);
        job.setRetryCount(0);
        job.setMaxRetries(3);

        JobPojo saved = jobRepository.save(job);
        log.info("JOB_SUBMITTED jobId={} user={}",job.getId(), user.getUsername());
        if (metricsService != null) metricsService.incrementTotalJobs();
        return saved;
    }

    @Transactional
    public JobPojo leaseJob() {
        ZonedDateTime threshold = ZonedDateTime.now().minusMinutes(5); // lease expires after 5 min
        List<JobPojo> candidates = jobRepository.findPendingOrExpiredLeases(JobStatus.PENDING, threshold);

        for (JobPojo job : candidates) {
            // Try to lease this job
            job.setStatus(JobStatus.RUNNING);
            job.setLeasedAt(ZonedDateTime.now());
            job.setRetryCount(job.getRetryCount() + 1);
            try {
                jobRepository.save(job);
                log.info("Job leased: id={}", job.getId());
                return job;
            } catch (Exception e) {
                // Optimistic locking or concurrent modification, try next
                log.warn("Failed to lease job id={}, trying next", job.getId());
            }
        }
        return null;
    }

    public List<JobPojo> getAllJobs() {
        return jobRepository.findAll();
    }

    public List<JobPojo> getJobsByStatus(JobStatus status) {
        return jobRepository.findByStatus(status);
    }
}