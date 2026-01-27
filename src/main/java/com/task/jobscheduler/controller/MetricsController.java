package com.task.jobscheduler.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.task.jobscheduler.api.MetricsService;

import java.util.Map;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    @Autowired
    private MetricsService metricsService;

    @GetMapping
    public Map<String, Integer> metrics() {
        return Map.of(
                "totalJobs", metricsService.getTotalJobs(),
                "completedJobs", metricsService.getCompletedJobs(),
                "failedJobs", metricsService.getFailedJobs(),
                "retries", metricsService.getRetries()
        );
    }
}
