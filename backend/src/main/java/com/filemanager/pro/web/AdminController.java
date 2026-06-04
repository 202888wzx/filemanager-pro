package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.service.FileService;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final JdbcTemplate jdbc;
    private final FileService fileService;

    public AdminController(JdbcTemplate jdbc, FileService fileService) {
        this.jdbc = jdbc;
        this.fileService = fileService;
    }

    @GetMapping("/users")
    public Result<List<Map<String, Object>>> users() {
        return Result.ok(jdbc.queryForList("SELECT id, username, display_name, role, enabled, created_at FROM sys_user ORDER BY id"));
    }

    @GetMapping("/roles")
    public Result<List<Map<String, Object>>> roles() {
        return Result.ok(Arrays.asList(
            com.filemanager.pro.Maps.of("code", "ADMIN", "name", "Admin"),
            com.filemanager.pro.Maps.of("code", "USER", "name", "User")
        ));
    }

    @GetMapping("/storage")
    public Result<Map<String, Object>> storage() {
        return Result.ok(com.filemanager.pro.Maps.of("summary", fileService.storageSummary()));
    }

    @PostMapping("/storage/check")
    public Result<Map<String, Object>> checkStorage() {
        return Result.ok(com.filemanager.pro.Maps.of("summary", fileService.storageSummary(), "checked", true));
    }
}
