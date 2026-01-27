package com.task.jobscheduler.api;

import com.task.jobscheduler.config.ApplicationProperties;
import com.task.jobscheduler.dao.JobRepository;
import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.pojo.JobPojo;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;

@Component
@Slf4j
public class JobWorker {

    @Autowired
    private JobRepository jobRepository;

    @Autowired(required = false)
    private MetricsService metricsService;

    @Autowired
    private RateLimiterService rateLimiterService;

    @Autowired
    private ApplicationProperties appProperties;

    @Scheduled(fixedDelay = 30000)
    @Transactional
    public void runWorker() {
        List<JobPojo> jobs = jobRepository.findTop5ByStatusOrderByCreatedAtAsc(JobStatus.PENDING);
        for (JobPojo job : jobs) {
            tryLeaseAndProcess(job);
        }
    }

    private void tryLeaseAndProcess(JobPojo job) {
        if (!leaseJob(job.getId())) {
            return;
        }
        log.info("JOB_STARTED jobId={}", job.getId());  
        try {
            process(job.getId());
            markCompleted(job.getId());
        } catch (Exception ex) {
            handleFailure(job.getId(), ex);
        }finally {
            rateLimiterService.jobCompleted(job.getUserId());
        }
    }

    public boolean leaseJob(Integer jobId) {
        int updated = jobRepository.leaseJobById(jobId, ZonedDateTime.now());
        return updated == 1;
    }

    private void process(int jobId) throws InterruptedException {
        // simulate real work
        Thread.sleep(2000);
    }

    public void markCompleted(Integer jobId) {
        JobPojo job = jobRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        job.setStatus(JobStatus.COMPLETED);
        job.setCompletedAt(ZonedDateTime.now());

        log.info("JOB_DONE jobId={}", job.getId());
        if (metricsService != null) {
            metricsService.incrementCompletedJobs();
        }

    }

    public void handleFailure(int jobId, Exception ex) {
        JobPojo job = jobRepository.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        log.error("JOB_FAILED jobId={}", job.getId(), ex);

        int retries = job.getRetryCount() + 1;
        job.setRetryCount(retries);

        if (retries > appProperties.getMaxRetries()) {
            job.setStatus(JobStatus.DEAD_LETTER);
            log.warn("JOB_MOVED_DLQ jobId={} retries={}", job.getId(), retries);

            if (metricsService != null) {
                metricsService.incrementFailedJobs();
            }
        } else {
            job.setStatus(JobStatus.PENDING);
            job.setLeasedAt(null);

            log.info("JOB_REQUEUED jobId={} retry={}", job.getId(), retries);
            if (metricsService != null) {
                metricsService.incrementRetries();
            }
        }
    }
}
