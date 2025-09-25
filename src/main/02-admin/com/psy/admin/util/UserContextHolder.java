package com.psy.admin.util;

import com.psy.admin.api.UserDetails;

public class UserContextHolder {
    static final ThreadLocal<UserDetails> context = new ThreadLocal<>();

    public static void set(UserDetails userDetails) {
        context.set(userDetails);
    }

    public static UserDetails get() {
        return context.get();
    }

    public static void clear() {
        context.remove();
    }
}