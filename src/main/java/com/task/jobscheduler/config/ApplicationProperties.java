package com.task.jobscheduler.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.Getter;

@Component
@Getter
public class ApplicationProperties {
    @Value("${db.name}")
    private String dbName;

    @Value("${db.user}")
    private String dbUser;

    @Value("${db.password}")
    private String dbPassword;

    @Value("${job.max-retries}")
    private int maxRetries;

    @Value("${job.max-concurrent}")
    private int maxConcurrent;

    @Value("${job.rate-per-minute}")
    private int ratePerMinute;

    @Value("${job.lease-timeout-seconds}")
    private int leaseTimeoutSeconds;
}
