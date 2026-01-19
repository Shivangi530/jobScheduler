package com.task.jobscheduler.controller;

import com.task.jobscheduler.api.JobService;
import com.task.jobscheduler.model.enums.JobStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private JobService jobService;

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("pendingJobs", jobService.getJobsByStatus(JobStatus.PENDING));
        model.addAttribute("runningJobs", jobService.getJobsByStatus(JobStatus.RUNNING));
        model.addAttribute("completedJobs", jobService.getJobsByStatus(JobStatus.COMPLETED));
        model.addAttribute("failedJobs", jobService.getJobsByStatus(JobStatus.FAILED));
        model.addAttribute("dlqJobs", jobService.getJobsByStatus(JobStatus.DEAD_LETTER));
        return "dashboard";
    }
}