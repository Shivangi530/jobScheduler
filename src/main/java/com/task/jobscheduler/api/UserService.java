package com.task.jobscheduler.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.task.jobscheduler.dao.UserRepository;
import com.task.jobscheduler.pojo.UserPojo;
import com.task.jobscheduler.security.AuthenticatedUser;

import jakarta.transaction.Transactional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public Integer getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }

        AuthenticatedUser user = (AuthenticatedUser) auth.getPrincipal();
        return user.getUserId();
    }

    @Transactional
    public UserPojo registerUser(String username, String apiKey) {
        if(userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        UserPojo user = new UserPojo();
        user.setUsername(username);
        user.setApiKey(apiKey);
        userRepository.save(user);
        return user;
    }
}