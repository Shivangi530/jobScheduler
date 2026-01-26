package com.task.jobscheduler.api;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.task.jobscheduler.security.AuthenticatedUser;

@Service
public class UserService {

    public Integer getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }

        AuthenticatedUser user = (AuthenticatedUser) auth.getPrincipal();
        return user.getUserId();
    }
}