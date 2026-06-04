package com.filemanager.pro.service;

import com.filemanager.pro.security.CurrentUser;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final JdbcTemplate jdbc;

    public TaskService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<String, Object> start(String type, CurrentUser user) {
        jdbc.update("INSERT INTO transfer_task(type, status, progress, created_by, file_name) VALUES (?, 'RUNNING', 0, ?, ?)",
            type, user.id(), type.toLowerCase() + "-demo.xlsx");
        Long id = jdbc.queryForObject("SELECT MAX(id) FROM transfer_task", Long.class);
        runDemoTask(id);
        return jdbc.queryForMap("SELECT * FROM transfer_task WHERE id = ?", id);
    }

    public List<Map<String, Object>> list() {
        return jdbc.queryForList("SELECT * FROM transfer_task ORDER BY id DESC LIMIT 100");
    }

    @Async("appTaskExecutor")
    public CompletableFuture<Void> runDemoTask(Long id) {
        for (int progress : java.util.Arrays.asList(20, 55, 80, 100)) {
            jdbc.update("UPDATE transfer_task SET progress = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                progress, progress == 100 ? "SUCCESS" : "RUNNING", id);
            try {
                Thread.sleep(250);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
        return CompletableFuture.completedFuture(null);
    }
}

