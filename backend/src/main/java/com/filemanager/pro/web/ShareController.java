package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.security.CurrentUser;
import com.filemanager.pro.security.UserContext;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/share")
public class ShareController {
    private final JdbcTemplate jdbc;

    public ShareController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/files/{fileId}")
    public Result<Map<String, Object>> create(@PathVariable Long fileId, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        CurrentUser user = UserContext.get(request);
        String code = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        int hours = ((Number) body.getOrDefault("hours", 24)).intValue();
        int maxVisits = ((Number) body.getOrDefault("maxVisits", 0)).intValue();
        jdbc.update("INSERT INTO file_share(file_id, owner_id, share_code, password, expire_at, max_visits) VALUES (?, ?, ?, ?, ?, ?)",
            fileId, user.id(), code, body.get("password"), LocalDateTime.now().plusHours(hours), maxVisits);
        return Result.ok(jdbc.queryForMap("SELECT * FROM file_share WHERE share_code = ?", code));
    }

    @PostMapping("/{id}/revoke")
    public Result<Void> revoke(@PathVariable Long id, HttpServletRequest request) {
        jdbc.update("UPDATE file_share SET revoked = TRUE WHERE id = ? AND owner_id = ?", id, UserContext.get(request).id());
        return Result.ok();
    }

    @GetMapping("/public/{code}")
    public Result<Map<String, Object>> publicInfo(@PathVariable String code) {
        return Result.ok(jdbc.queryForMap("SELECT s.*, f.original_name, f.size_bytes FROM file_share s JOIN file_record f ON s.file_id = f.id " +
            "WHERE s.share_code = ? AND s.revoked = FALSE", code));
    }
}
