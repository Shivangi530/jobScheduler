package com.task.jobscheduler.api;

import com.task.jobscheduler.dao.JobRepository;
import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.pojo.JobPojo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

@Service
@Slf4j
public class JobService{

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private RateLimiterService rateLimiterService;

    @Autowired
    private MeterRegistry meterRegistry;

    private final Counter jobsSubmitted = Counter.builder("jobs.submitted").register(meterRegistry);
    private final Counter jobsCompleted = Counter.builder("jobs.completed").register(meterRegistry);
    private final Counter jobsFailed = Counter.builder("jobs.failed").register(meterRegistry);

    public JobPojo submitJob(Integer userId, String payload, String idempotencyKey) {
        if (!rateLimiterService.canSubmitJob(userId)) {
            throw new RuntimeException("Rate limit exceeded");
        }

        if (idempotencyKey != null) {
            Optional<JobPojo> existing = jobRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                log.info("Job already exists for idempotencyKey: {}", idempotencyKey);
                return existing.get();
            }
        }

        JobPojo job = new JobPojo();
        job.setUserId(userId);
        job.setPayload(payload);
        job.setIdempotencyKey(idempotencyKey);
        job.setStatus(JobStatus.PENDING);
        job.setRetryCount(0);
        job.setMaxRetries(3);

        JobPojo saved = jobRepository.save(job);
        rateLimiterService.jobSubmitted(userId);
        jobsSubmitted.increment();
        log.info("Job submitted: id={}, userId={}", saved.getId(), userId);
        return saved;
    }

    public JobPojo getJobStatus(Integer jobId) {
        return jobRepository.findById(jobId);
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

    @Transactional
    public void completeJob(Integer jobId) {
        JobPojo job = jobRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        job.setStatus(JobStatus.COMPLETED);
        job.setCompletedAt(ZonedDateTime.now());
        jobRepository.save(job);
        rateLimiterService.jobCompleted(job.getUserId());
        jobsCompleted.increment();
        log.info("Job completed: id={}", jobId);
    }

    @Transactional
    public void failJob(Integer jobId, String errorMessage) {
        JobPojo job = jobRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        if (job.getRetryCount() >= job.getMaxRetries()) {
            job.setStatus(JobStatus.DEAD_LETTER);
            rateLimiterService.jobCompleted(job.getUserId()); // release the slot
            log.error("Job moved to DLQ: id={}, error={}", jobId, errorMessage);
        } else {
            job.setStatus(JobStatus.PENDING);
            log.warn("Job failed, retrying: id={}, retry={}, error={}", jobId, job.getRetryCount(), errorMessage);
        }
        job.setErrorMessage(errorMessage);
        jobRepository.save(job);
        jobsFailed.increment();
    }

    public List<JobPojo> getAllJobs() {
        return jobRepository.findAll();
    }

    public List<JobPojo> getJobsByStatus(JobStatus status) {
        return jobRepository.findByStatus(status);
    }
}