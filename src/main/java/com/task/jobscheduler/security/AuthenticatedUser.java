package com.task.jobscheduler.security;

public class AuthenticatedUser {

    private final Integer userId;
    private final String username;

    public AuthenticatedUser(Integer userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}
