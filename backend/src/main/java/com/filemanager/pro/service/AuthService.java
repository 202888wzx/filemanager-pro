package com.filemanager.pro.service;

import com.filemanager.pro.ApiException;
import com.filemanager.pro.security.TokenService;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final JdbcTemplate jdbc;
    private final TokenService tokenService;

    public AuthService(JdbcTemplate jdbc, TokenService tokenService) {
        this.jdbc = jdbc;
        this.tokenService = tokenService;
    }

    public Map<String, Object> login(String username, String password) {
        Map<String, Object> user = jdbc.queryForList(
            "SELECT id, username, display_name, role, avatar FROM sys_user WHERE username = ? AND password = ? AND enabled = TRUE",
            username, password).stream().findFirst().orElseThrow(() -> new ApiException("Bad username or password"));
        String token = tokenService.create(((Number) user.get("ID")).longValue(), (String) user.get("USERNAME"), (String) user.get("ROLE"));
        return com.filemanager.pro.Maps.of("token", token, "user", user);
    }

    public Map<String, Object> profile(Long id) {
        return jdbc.queryForList("SELECT id, username, display_name, role, avatar FROM sys_user WHERE id = ?", id)
            .stream().findFirst().orElseThrow(() -> new ApiException("User not found"));
    }
}
