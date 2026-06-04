package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.service.JobService;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LogController {
    private final JdbcTemplate jdbc;
    private final JobService jobService;

    public LogController(JdbcTemplate jdbc, JobService jobService) {
        this.jdbc = jdbc;
        this.jobService = jobService;
    }

    @GetMapping("/logs")
    public Result<List<Map<String, Object>>> logs(@RequestParam(required = false) String keyword) {
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        return Result.ok(jdbc.queryForList("SELECT * FROM operation_log WHERE username LIKE ? OR action LIKE ? OR target LIKE ? ORDER BY id DESC LIMIT 200",
            like, like, like));
    }

    @GetMapping("/jobs")
    public Result<List<Map<String, Object>>> jobs() {
        return Result.ok(jobService.logs());
    }

    @PostMapping("/jobs/trigger")
    public Result<Map<String, Object>> trigger(@RequestParam String name) {
        return Result.ok(jobService.trigger(name));
    }
}
