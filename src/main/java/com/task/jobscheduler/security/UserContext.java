package com.task.jobscheduler.security;

public class UserContext {
    private static final ThreadLocal<Integer> currentUser = new ThreadLocal<>();

    public static void set(Integer userId) {
        currentUser.set(userId);
    }

    public static Integer get() {
        return currentUser.get();
    }

    public static void clear() {
        currentUser.remove();
    }
}
