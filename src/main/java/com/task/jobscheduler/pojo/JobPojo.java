package com.task.jobscheduler.pojo;

import com.task.jobscheduler.model.enums.JobStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Getter
@Setter
@Entity
@Table( uniqueConstraints = {
        @UniqueConstraint(columnNames = {"userId", "idempotencyKey"})
})
public class JobPojo extends AbstractPojo{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private Integer userId;
    @Column(columnDefinition = "TEXT")
    private String payload;
    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.PENDING;
    private Integer retryCount = 0;
    @Column(nullable = false)
    private String idempotencyKey;
    private ZonedDateTime leasedAt;
    private ZonedDateTime completedAt;
}
