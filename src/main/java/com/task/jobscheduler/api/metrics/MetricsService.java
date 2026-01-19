package com.task.jobscheduler.api.metrics;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MetricsService {
    private final AtomicInteger totalJobs = new AtomicInteger(0);
    private final AtomicInteger completedJobs = new AtomicInteger(0);
    private final AtomicInteger failedJobs = new AtomicInteger(0);
    private final AtomicInteger retries = new AtomicInteger(0);

    public void incrementTotalJobs() { totalJobs.incrementAndGet(); }
    public void incrementCompletedJobs() { completedJobs.incrementAndGet(); }
    public void incrementFailedJobs() { failedJobs.incrementAndGet(); }
    public void incrementRetries() { retries.incrementAndGet(); }

    public int getTotalJobs() { return totalJobs.get(); }
    public int getCompletedJobs() { return completedJobs.get(); }
    public int getFailedJobs() { return failedJobs.get(); }
    public int getRetries() { return retries.get(); }
}
