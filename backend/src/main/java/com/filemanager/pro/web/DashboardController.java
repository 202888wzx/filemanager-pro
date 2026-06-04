package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.service.FileService;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final JdbcTemplate jdbc;
    private final FileService fileService;

    public DashboardController(JdbcTemplate jdbc, FileService fileService) {
        this.jdbc = jdbc;
        this.fileService = fileService;
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        Integer today = jdbc.queryForObject("SELECT COUNT(*) FROM file_record WHERE DATE(created_at) = CURRENT_DATE", Integer.class);
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM file_record WHERE deleted = FALSE", Integer.class);
        Long bytes = jdbc.queryForObject("SELECT COALESCE(SUM(size_bytes),0) FROM file_record WHERE deleted = FALSE", Long.class);
        Integer exports = jdbc.queryForObject("SELECT COUNT(*) FROM transfer_task WHERE type = 'EXPORT' AND DATE(created_at) = CURRENT_DATE", Integer.class);
        return Result.ok(com.filemanager.pro.Maps.of("todayUploads", today, "totalFiles", total, "storageBytes", bytes, "todayExports", exports, "storage", fileService.storageSummary()));
    }

    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend() {
        return Result.ok(jdbc.queryForList("SELECT * FROM daily_stat ORDER BY stat_date DESC LIMIT 7"));
    }
}

