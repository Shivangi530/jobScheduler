package com.task.jobscheduler.api;

import com.task.jobscheduler.config.ApplicationProperties;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.ZonedDateTime;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimiterService {

    @Autowired
    private ApplicationProperties prop;

    private final ConcurrentHashMap<Integer, AtomicInteger> userConcurrentJobs = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Integer, Queue<ZonedDateTime>> userSubmissions = new ConcurrentHashMap<>();

    public boolean canSubmitJob(Integer userId) {
        System.out.println("userConcurrentJobs: " + userConcurrentJobs.toString());
        System.out.println("userSubmissions: " + userSubmissions.toString());
        Queue<ZonedDateTime> timestamps = userSubmissions.computeIfAbsent(userId, k -> new ConcurrentLinkedQueue<>());

        ZonedDateTime cutoff = ZonedDateTime.now().minusMinutes(1);

        while (!timestamps.isEmpty() && timestamps.peek().isBefore(cutoff)) {
            timestamps.poll();
        }

        if (timestamps.size() >= prop.getRatePerMinute()) {
            return false;
        }

        AtomicInteger running = userConcurrentJobs.computeIfAbsent(userId, k -> new AtomicInteger(0));

        return running.get() < prop.getMaxConcurrent();
    }


    public void jobSubmitted(Integer userId) {
        userConcurrentJobs
                .computeIfAbsent(userId, k -> new AtomicInteger(0))
                .incrementAndGet();

        userSubmissions
                .computeIfAbsent(userId, k -> new ConcurrentLinkedQueue<>())
                .add(ZonedDateTime.now());
    }

    public void jobCompleted(Integer userId) {
        AtomicInteger running = userConcurrentJobs.get(userId);
        if (running != null && running.get() > 0) {
            running.decrementAndGet();
        }
    }
}
