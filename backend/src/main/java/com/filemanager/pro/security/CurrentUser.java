package com.filemanager.pro.security;

public class CurrentUser {
    private final Long id;
    private final String username;
    private final String role;

    public CurrentUser(Long id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public boolean admin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public Long id() {
        return id;
    }

    public String username() {
        return username;
    }

    public String role() {
        return role;
    }
}

