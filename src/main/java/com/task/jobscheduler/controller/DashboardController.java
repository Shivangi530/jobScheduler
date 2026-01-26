package com.task.jobscheduler.controller;

import com.task.jobscheduler.api.JobService;
import com.task.jobscheduler.api.UserService;
import com.task.jobscheduler.model.enums.JobStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private JobService jobService;

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String dashboard(Model model) {
        Integer userId = userService.getCurrentUserId();
        model.addAttribute("pendingJobs", jobService.getJobsByStatus(userId, JobStatus.PENDING));
        model.addAttribute("runningJobs", jobService.getJobsByStatus(userId, JobStatus.RUNNING));
        model.addAttribute("completedJobs", jobService.getJobsByStatus(userId, JobStatus.COMPLETED));
        model.addAttribute("failedJobs", jobService.getJobsByStatus(userId, JobStatus.FAILED));
        model.addAttribute("dlqJobs", jobService.getJobsByStatus(userId, JobStatus.DEAD_LETTER));
        return "dashboard";
    }
}