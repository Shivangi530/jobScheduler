package com.task.jobscheduler.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class ApplicationProperties {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${job.max-retries}")
    private int maxRetries;

    @Value("${job.max-concurrent}")
    private int maxConcurrent;

    @Value("${job.rate-per-minute}")
    private int ratePerMinute;

    @Value("${job.lease-timeout-minutes}")
    private int leaseTimeoutMinutes;
}
