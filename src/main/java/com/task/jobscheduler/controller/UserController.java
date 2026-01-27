package com.task.jobscheduler.controller;

import com.task.jobscheduler.api.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.task.jobscheduler.api.RateLimiterService;    

import com.task.jobscheduler.model.form.UserForm;
import com.task.jobscheduler.pojo.UserPojo; 

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;
    
    @PostMapping
    public ResponseEntity<?> registerUser(@RequestBody UserForm request) {
        String username = request.getUsername();
        String apiKey = request.getApiKey();
        UserPojo user = userService.registerUser(username, apiKey);
        return ResponseEntity.ok("User registered with ID: " + user.getId());
    }
}