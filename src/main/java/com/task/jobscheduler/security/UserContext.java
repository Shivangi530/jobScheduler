package com.task.jobscheduler.security;

import com.task.jobscheduler.pojo.UserPojo;

public class UserContext {
    private static final ThreadLocal<UserPojo> currentUser = new ThreadLocal<>();

    public static void set(UserPojo user) {
        currentUser.set(user);
    }

    public static UserPojo get() {
        return currentUser.get();
    }

    public static void clear() {
        currentUser.remove();
    }
}
