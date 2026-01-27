package com.task.jobscheduler.controller;

import com.task.jobscheduler.api.JobService;
import com.task.jobscheduler.api.MetricsService;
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

    @Autowired
    private MetricsService metricsService;

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalCount", metricsService.getTotalJobs());
        model.addAttribute("failedCount", metricsService.getFailedJobs());

        try {
            Integer userId = userService.getCurrentUserId();
            model.addAttribute("runningJobs", jobService.getJobsByStatus(userId, JobStatus.PENDING));
            model.addAttribute("failedJobs", jobService.getJobsByStatus(userId, JobStatus.RUNNING));
            model.addAttribute("completedJobs", jobService.getJobsByStatus(userId, JobStatus.COMPLETED));
            model.addAttribute("failedJobs", jobService.getJobsByStatus(userId, JobStatus.FAILED));
        } catch (Exception e) {
            model.addAttribute("runningJobs", null);
            model.addAttribute("failedJobs", null);
            model.addAttribute("completedJobs", null);
            model.addAttribute("failedJobs", null);
        }

        return "index";
    }
}