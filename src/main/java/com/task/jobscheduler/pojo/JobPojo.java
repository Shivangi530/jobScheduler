package com.task.jobscheduler.pojo;

import com.task.jobscheduler.model.enums.JobStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Getter
@Setter
@Entity
@Table
public class JobPojo extends AbstractPojo{
    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Integer id;
    @Column(nullable = false)
    private Integer userId;
    private String payload;
    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.PENDING;
    private Integer retryCount = 0;
    private Integer maxRetries = 3;
    private String idempotencyKey;
    private ZonedDateTime leasedAt;
    private ZonedDateTime completedAt;
    private String errorMessage;
}
