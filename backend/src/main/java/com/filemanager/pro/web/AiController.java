package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.security.UserContext;
import com.filemanager.pro.service.AiService;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/files/{fileId}/description")
    public Result<Map<String, Object>> description(@PathVariable Long fileId, HttpServletRequest request) {
        return Result.ok(aiService.createDescriptionTask(fileId, UserContext.get(request)));
    }

    @GetMapping("/files/{fileId}/suggest")
    public Result<Map<String, Object>> suggest(@PathVariable Long fileId) {
        return Result.ok(aiService.suggest(fileId));
    }

    @PostMapping("/ask")
    public Result<Map<String, Object>> ask(@RequestBody Map<String, String> body, HttpServletRequest request) {
        return Result.ok(aiService.ask(body.getOrDefault("question", ""), UserContext.get(request)));
    }

    @GetMapping("/tasks")
    public Result<List<Map<String, Object>>> tasks() {
        return Result.ok(aiService.tasks());
    }

    @GetMapping("/config")
    public Result<Map<String, Object>> config() {
        return Result.ok(aiService.config());
    }

    @PostMapping("/config/test")
    public Result<Map<String, Object>> test() {
        return Result.ok(com.filemanager.pro.Maps.of("success", true, "message", "AI config endpoint is reachable"));
    }
}
