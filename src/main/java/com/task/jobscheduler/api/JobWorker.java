package com.task.jobscheduler.api;

import com.task.jobscheduler.pojo.JobPojo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JobWorker {

    @Autowired
    private JobService jobService;

    @Scheduled(fixedDelay = 5000) // poll every 5 seconds
    public void processJobs() {
        JobPojo job = jobService.leaseJob();
        if (job != null) {
            try {
                // Simulate processing
                Thread.sleep(2000); // 2 seconds
                // For demo, assume success if payload contains "success"
                if (job.getPayload().contains("fail")) {
                    throw new RuntimeException("Simulated failure");
                }
                jobService.completeJob(job.getId());
            } catch (Exception e) {
                jobService.failJob(job.getId(), e.getMessage());
            }
        }
    }
}