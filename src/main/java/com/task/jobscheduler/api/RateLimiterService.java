package com.task.jobscheduler.api;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimiterService {

    private final ConcurrentHashMap<Integer, AtomicInteger> userConcurrentJobs = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, LocalDateTime> userLastSubmit = new ConcurrentHashMap<>();
    private final int maxConcurrent = 5;
    private final int maxPerMinute = 10;

    public boolean canSubmitJob(Integer userId) {
        // Check concurrent jobs
        AtomicInteger concurrent = userConcurrentJobs.computeIfAbsent(userId, k -> new AtomicInteger(0));
        if (concurrent.get() >= maxConcurrent) {
            return false;
        }

        // Check rate limit
        LocalDateTime last = userLastSubmit.get(userId);
        if (last != null && last.isAfter(LocalDateTime.now().minusMinutes(1))) {
            // Count submissions in last minute, but for simplicity, just check time
            // In real impl, use a queue or counter
            return false;
        }

        return true;
    }

    public void jobSubmitted(Integer userId) {
        userConcurrentJobs.computeIfAbsent(userId, k -> new AtomicInteger(0)).incrementAndGet();
        userLastSubmit.put(userId, LocalDateTime.now());
    }

    public void jobCompleted(Integer userId) {
        AtomicInteger concurrent = userConcurrentJobs.get(userId);
        if (concurrent != null) {
            concurrent.decrementAndGet();
        }
    }
}