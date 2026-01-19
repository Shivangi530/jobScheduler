package com.task.jobscheduler.api;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    public Integer getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String username = auth.getName();
        return getUserIdFromUsername(username);
    }

    private Integer getUserIdFromUsername(String username) {
        // Simple mapping for prototype
        switch (username) {
            case "user1": return 1;
            case "user2": return 2;
            default: return 1;
        }
    }
}