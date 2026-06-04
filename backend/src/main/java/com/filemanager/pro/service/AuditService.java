package com.filemanager.pro.service;

import com.filemanager.pro.security.CurrentUser;
import javax.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final JdbcTemplate jdbc;

    public AuditService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void log(CurrentUser user, HttpServletRequest request, String action, String target, boolean success, String message) {
        String ip = request == null ? "" : request.getRemoteAddr();
        String ua = request == null ? "" : request.getHeader("User-Agent");
        jdbc.update("INSERT INTO operation_log(user_id, username, action, target, ip, user_agent, success, message) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            user.id(), user.username(), action, target, ip, ua, success, message);
    }
}
