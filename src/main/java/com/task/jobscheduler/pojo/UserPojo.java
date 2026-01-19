package com.task.jobscheduler.pojo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class UserPojo extends AbstractPojo{
    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    private Integer id;
    @Column(nullable = false, unique = true)
    private String username;
    @Column(nullable = false, unique = true)
    private String apiKey;
    // Max RUNNING jobs at a time
    private Integer maxConcurrentJobs = 5;
    // Max job submissions per minute
    private Integer rateLimitPerMinute = 10;
    private Boolean active = true;
}
