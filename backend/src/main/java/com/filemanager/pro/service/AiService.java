package com.filemanager.pro.service;

import com.filemanager.pro.ApiException;
import com.filemanager.pro.security.CurrentUser;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AiService {
    private final JdbcTemplate jdbc;
    private final boolean enabled;

    public AiService(JdbcTemplate jdbc, @Value("${ai.enabled:false}") boolean enabled) {
        this.jdbc = jdbc;
        this.enabled = enabled;
    }

    public Map<String, Object> createDescriptionTask(Long fileId, CurrentUser user) {
        if (!enabled) {
            throw new ApiException("AI is disabled. Set ai.enabled=true to enable it.");
        }
        Map<String, Object> file = jdbc.queryForMap("SELECT * FROM file_record WHERE id = ?", fileId);
        String prompt = "Generate description and tags for file: " + file.get("ORIGINAL_NAME");
        Long taskId = createTask("DESCRIPTION", prompt, fileId, user.id());
        runDescription(taskId, fileId, (String) file.get("ORIGINAL_NAME"));
        return jdbc.queryForMap("SELECT * FROM ai_task WHERE id = ?", taskId);
    }

    public Map<String, Object> suggest(Long fileId) {
        Map<String, Object> file = jdbc.queryForMap("SELECT original_name FROM file_record WHERE id = ?", fileId);
        String name = ((String) file.get("ORIGINAL_NAME")).toLowerCase();
        String folder = name.contains("contract") ? "Contracts"
            : name.contains("report") || name.contains("excel") || name.endsWith(".xlsx") ? "Reports"
            : name.contains("png") || name.contains("jpg") ? "Images" : "Reports";
        return com.filemanager.pro.Maps.of("fileId", fileId, "suggestedFolder", folder, "reason", "MVP suggestion based on file name keywords");
    }

    public Map<String, Object> ask(String question, CurrentUser user) {
        String like = "%" + question.replace(" ", "%") + "%";
        List<Map<String, Object>> files = jdbc.queryForList("SELECT id, original_name, file_ext, size_bytes, created_at, file_ext_attr " +
            "FROM file_record WHERE deleted = FALSE AND (original_name LIKE ? OR file_ext_attr LIKE ?) ORDER BY id DESC LIMIT 10", like, like);
        return com.filemanager.pro.Maps.of("answer", files.isEmpty() ? "No matching files found." : "Found " + files.size() + " related files.", "files", files);
    }

    public List<Map<String, Object>> tasks() {
        return jdbc.queryForList("SELECT * FROM ai_task ORDER BY id DESC LIMIT 50");
    }

    public Map<String, Object> config() {
        return com.filemanager.pro.Maps.of("enabled", enabled, "ocr", "reserved", "status", enabled ? "ready" : "disabled");
    }

    @Async("appTaskExecutor")
    public CompletableFuture<Void> runDescription(Long taskId, Long fileId, String fileName) {
        String result = "{\"description\":\"" + fileName + " is an enterprise file asset.\",\"tags\":[\"file\",\"MVP\",\"AI\"]}";
        jdbc.update("UPDATE ai_task SET status = 'SUCCESS', result = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?", result, taskId);
        jdbc.update("UPDATE file_record SET ai_processed = TRUE, file_ext_attr = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?", result, fileId);
        return CompletableFuture.completedFuture(null);
    }

    private Long createTask(String type, String prompt, Long fileId, Long userId) {
        jdbc.update("INSERT INTO ai_task(type, status, prompt, related_file_id, created_by) VALUES (?, 'RUNNING', ?, ?, ?)",
            type, prompt, fileId, userId);
        return jdbc.queryForObject("SELECT MAX(id) FROM ai_task", Long.class);
    }
}
