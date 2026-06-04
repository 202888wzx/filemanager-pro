package com.filemanager.pro.security;

import javax.servlet.http.HttpServletRequest;

public final class UserContext {
    private UserContext() {
    }

    public static CurrentUser get(HttpServletRequest request) {
        Object user = request.getAttribute(AuthInterceptor.USER_ATTR);
        if (user instanceof CurrentUser) {
            return (CurrentUser) user;
        }
        return new CurrentUser(0L, "anonymous", "USER");
    }
}
