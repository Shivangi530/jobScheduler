package com.task.jobscheduler.api;

import com.task.jobscheduler.dao.JobRepository;
import com.task.jobscheduler.dao.UserRepository;
import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.pojo.JobPojo;
import com.task.jobscheduler.pojo.UserPojo;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired(required = false)
    private MetricsService metricsService;

    public JobPojo submitJob(Integer userId, String payload, String idempotencyKey) {

        UserPojo user = getUserOrThrow(userId);

        JobPojo existingJob = findExistingJob(user.getId(), idempotencyKey);
        if (existingJob != null) {
            log.info("Job already exists for idempotencyKey={}", idempotencyKey);
            throw new RuntimeException("Job with the same idempotency key already exists");
        }

        JobPojo job = createJob(user.getId(), payload, idempotencyKey);
        JobPojo savedJob = jobRepository.save(job);

        log.info("JOB_SUBMITTED jobId={} user={}", savedJob.getId(), user.getUsername());
        if (metricsService != null) {
            metricsService.incrementTotalJobs();
        }

        return savedJob;
    }

    public List<JobPojo> getAllJobs(Integer userId) {
        getUserOrThrow(userId);
        return jobRepository.findByUserId(userId);
    }

    public List<JobPojo> getJobsByStatus(Integer userId, JobStatus status) {
        getUserOrThrow(userId);
        return jobRepository.findByUserIdAndStatus(userId, status);
    }

    public JobPojo getJobStatus(Integer userId, Integer jobId) {
        getUserOrThrow(userId);
        JobPojo job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getUserId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        return job;
    }

    // -------------------- HELPERS --------------------

    private UserPojo getUserOrThrow(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    }

    private JobPojo findExistingJob(Integer userId, String idempotencyKey) {
        if (idempotencyKey == null) {
            return null;
        }
        return jobRepository
                .findByUserIdAndIdempotencyKey(userId, idempotencyKey)
                .orElse(null);
    }

    private JobPojo createJob(Integer userId, String payload, String idempotencyKey) {
        JobPojo job = new JobPojo();
        job.setUserId(userId);
        job.setPayload(payload);
        job.setIdempotencyKey(idempotencyKey);
        job.setStatus(JobStatus.PENDING);
        job.setRetryCount(0);
        return job;
    }
}
