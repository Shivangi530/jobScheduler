package com.task.jobscheduler.api;

import com.task.jobscheduler.api.metrics.MetricsService;
import com.task.jobscheduler.config.ApplicationProperties;
import com.task.jobscheduler.dao.JobRepository;
import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.pojo.JobPojo;

import lombok.extern.slf4j.Slf4j;

import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
public class JobWorker {

    @Autowired
    private JobRepository jobRepository;
    @Autowired(required = false)
    private MetricsService metricsService;
    @Autowired
    private ApplicationProperties appProperties;
    

    @Scheduled(fixedDelay = 5000)
    public void runWorker() {
        List<JobPojo> jobs = jobRepository.findTop5ByStatusOrderByCreatedAtAsc(JobStatus.PENDING);
        for (JobPojo job : jobs) {
            processJob(job);
        }
    }

    @Transactional
    protected void processJob(JobPojo job) {
        int leased = jobRepository.leaseJobById(job.getId(), ZonedDateTime.now());
        if (leased == 0) {
            return; // another worker leased it
        }

        log.info("JOB_STARTED jobId={} user={}", job.getId(), job.getUserId());

        try {
            // Simulate work (replace with real processing)
            Thread.sleep(2000);

            job.setStatus(JobStatus.COMPLETED);
            job.setCompletedAt(ZonedDateTime.now());
            jobRepository.save(job);

            log.info("JOB_DONE jobId={}", job.getId());
            if (metricsService != null) metricsService.incrementCompletedJobs();

        } catch (Exception ex) {
            log.error("JOB_FAILED jobId={}", job.getId(), ex);
            // On failure, increment retry and decide DLQ or requeue
            JobPojo fresh = jobRepository.findById(job.getId()).orElse(job);
            int retries = (fresh.getRetryCount() == null ? 0 : fresh.getRetryCount()) + 1;
            fresh.setRetryCount(retries);

            if (retries > (appProperties.getMaxRetries())) {
                fresh.setStatus(JobStatus.DEAD_LETTER);
                log.warn("JOB_MOVED_DLQ jobId={} retries={}", fresh.getId(), retries);
                if (metricsService != null) metricsService.incrementFailedJobs();
            } else {
                fresh.setStatus(JobStatus.PENDING);
                fresh.setLeasedAt(null);
                log.info("JOB_REQUEUED jobId={} retry={}", fresh.getId(), retries);
                if (metricsService != null) metricsService.incrementRetries();
            }
            jobRepository.save(fresh);
        }
    }
}