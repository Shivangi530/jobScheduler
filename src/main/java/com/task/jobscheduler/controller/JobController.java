package com.task.jobscheduler.controller;

import com.task.jobscheduler.api.JobService;
import com.task.jobscheduler.api.UserService;
import com.task.jobscheduler.model.enums.JobStatus;
import com.task.jobscheduler.model.form.JobForm;
import com.task.jobscheduler.pojo.JobPojo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
        Integer userId = userService.getCurrentUserId();
        return jobService.getJobStatus(userId, id);
    }

    @GetMapping
    public List<JobPojo> getAllJobs(@RequestParam(required = false) JobStatus status) {
        Integer userId = userService.getCurrentUserId();
        List<JobPojo> jobs = status != null ? jobService.getJobsByStatus(userId, status) : jobService.getAllJobs(userId);
        return jobs;
    }
}
