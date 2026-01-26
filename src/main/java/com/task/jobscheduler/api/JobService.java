package com.task.jobscheduler.api;

import com.task.jobscheduler.dao.JobRepository;
import com.task.jobscheduler.dao.UserRepository;
import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.pojo.JobPojo;
import com.task.jobscheduler.pojo.UserPojo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;
import com.task.jobscheduler.api.metrics.MetricsService;
import com.task.jobscheduler.config.ApplicationProperties;

@Service
@Slf4j
public class JobService{

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired(required = false)
    private MetricsService metricsService;

    @Autowired
    private ApplicationProperties appProperties;    

    public JobPojo submitJob(Integer userId, String payload, String idempotencyKey) {
        Optional<UserPojo> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        UserPojo user = userOpt.get();
        if (idempotencyKey != null) {
            Optional<JobPojo> existing = jobRepository.findByUserIdAndIdempotencyKey(user.getId(), idempotencyKey);
            if (existing.isPresent()) {
                log.info("Job already exists for idempotencyKey: {}", idempotencyKey);
                return existing.get();
            }
        }

        ZonedDateTime oneMinuteAgo = ZonedDateTime.now().minusMinutes(1);
        long jobsLastMin = jobRepository.countByUserIdAndCreatedAtAfter(user.getId(), oneMinuteAgo);
        if (jobsLastMin >= appProperties.getRatePerMinute()) {
            throw new RuntimeException("Rate limit exceeded");
        }

        Long jobsInProgress = jobRepository.countByUserIdAndStatus(user.getId(), JobStatus.RUNNING);
        if (jobsInProgress >= appProperties.getMaxConcurrent()) {
            throw new RuntimeException("Max concurrent jobs exceeded");
        }
        JobPojo job = new JobPojo();
        job.setUserId(user.getId());
        job.setPayload(payload);
        job.setIdempotencyKey(idempotencyKey);
        job.setStatus(JobStatus.PENDING);
        job.setRetryCount(0);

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

    public List<JobPojo> getAllJobs(Integer userId) {
        return jobRepository.findByUserId(userId);
    }

    public List<JobPojo> getJobsByStatus(Integer userId, JobStatus status) {
        return jobRepository.findByUserIdAndStatus(userId, status);
    }

    public JobPojo getJobStatus(Integer userId, Integer jobId) {
        Optional<UserPojo> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        Optional<JobPojo> job = jobRepository.findById(jobId);
        if (job.isPresent() && job.get().getUserId().equals(userId)) {
            return job.get();
        } else {
            throw new RuntimeException("Job not found or access denied");
        }
    }
}