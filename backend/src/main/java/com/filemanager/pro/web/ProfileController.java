package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.security.UserContext;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final JdbcTemplate jdbc;

    public ProfileController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/tokens")
    public Result<List<Map<String, Object>>> tokens() {
        return Result.ok(java.util.Arrays.asList(com.filemanager.pro.Maps.of("name", "榛樿API Token", "createdAt", "MVP婕旂ず", "status", "enabled")));
    }

    @PostMapping("/password")
    public Result<Void> password(@RequestBody Map<String, String> body, HttpServletRequest request) {
        jdbc.update("UPDATE sys_user SET password = ? WHERE id = ?", body.get("newPassword"), UserContext.get(request).id());
        return Result.ok();
    }

    @GetMapping("/shares")
    public Result<List<Map<String, Object>>> shares(HttpServletRequest request) {
        return Result.ok(jdbc.queryForList("SELECT * FROM file_share WHERE owner_id = ? ORDER BY id DESC", UserContext.get(request).id()));
    }
}

