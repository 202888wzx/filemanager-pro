package com.filemanager.pro.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class JobService {
    private final JdbcTemplate jdbc;
    private final String storagePath;

    public JobService(JdbcTemplate jdbc, @Value("${file.storage.path}") String storagePath) {
        this.jdbc = jdbc;
        this.storagePath = storagePath;
    }

    public List<Map<String, Object>> logs() {
        return jdbc.queryForList("SELECT * FROM job_execution_log ORDER BY id DESC LIMIT 100");
    }

    public Map<String, Object> trigger(String jobName) {
        long start = System.currentTimeMillis();
        String status = "SUCCESS";
        String error = null;
        try {
            if ("daily-stat".equals(jobName)) {
                dailyStat();
            } else if ("disk-check".equals(jobName)) {
                diskCheck();
            } else if ("cleanup-temp".equals(jobName) || "cleanup-links".equals(jobName)) {
                // Conservative no-op for MVP.
            } else {
                throw new IllegalArgumentException("Unknown job: " + jobName);
            }
        } catch (Exception ex) {
            status = "FAILED";
            error = ex.getMessage();
        }
        long duration = System.currentTimeMillis() - start;
        jdbc.update("INSERT INTO job_execution_log(job_name, status, duration_ms, error_message) VALUES (?, ?, ?, ?)",
            jobName, status, duration, error);
        return com.filemanager.pro.Maps.of("jobName", jobName, "status", status, "durationMs", duration);
    }

    public void dailyStat() {
        Integer uploads = jdbc.queryForObject("SELECT COUNT(*) FROM file_record WHERE DATE(created_at) = CURRENT_DATE", Integer.class);
        Integer files = jdbc.queryForObject("SELECT COUNT(*) FROM file_record WHERE deleted = FALSE", Integer.class);
        Integer exports = jdbc.queryForObject("SELECT COUNT(*) FROM transfer_task WHERE type = 'EXPORT' AND DATE(created_at) = CURRENT_DATE", Integer.class);
        Long bytes = jdbc.queryForObject("SELECT COALESCE(SUM(size_bytes),0) FROM file_record WHERE deleted = FALSE", Long.class);
        int updated = jdbc.update("UPDATE daily_stat SET upload_count = ?, file_count = ?, export_count = ?, storage_bytes = ? WHERE stat_date = ?",
            uploads, files, exports, bytes, LocalDate.now());
        if (updated == 0) {
            jdbc.update("INSERT INTO daily_stat(stat_date, upload_count, file_count, export_count, storage_bytes) VALUES (?, ?, ?, ?, ?)",
                LocalDate.now(), uploads, files, exports, bytes);
        }
    }

    public void diskCheck() throws Exception {
        Path root = Paths.get(storagePath);
        Files.createDirectories(root);
        long usable = root.toFile().getUsableSpace();
        if (usable < 1024L * 1024 * 1024) {
            throw new IllegalStateException("Storage usable space is below 1GB: " + usable);
        }
    }
}
