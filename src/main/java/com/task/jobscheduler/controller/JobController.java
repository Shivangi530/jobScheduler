package com.task.jobscheduler.controller;

import com.task.jobscheduler.api.JobService;
import com.task.jobscheduler.api.UserService;
import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.model.form.JobForm;
import com.task.jobscheduler.pojo.JobPojo;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @PostMapping
    public JobPojo submitJob(@RequestBody JobForm request) {
        Integer userId = userService.getCurrentUserId();

        String payload = request.getPayload();
        String idempotencyKey = request.getIdempotencyKey();
        JobPojo job = jobService.submitJob(userId, payload, idempotencyKey);
        return job;
    }

    @GetMapping("/{id}")
    public JobPojo getJobStatus(@PathVariable Integer id) {
        return jobService.getJobStatus(id);
    }

    @GetMapping
    public List<JobPojo> getAllJobs(@RequestParam(required = false) JobStatus status) {
        List<JobPojo> jobs = status != null ? jobService.getJobsByStatus(status) : jobService.getAllJobs();
        return jobs;
    }
}
