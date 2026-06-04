package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.security.UserContext;
import com.filemanager.pro.service.TaskService;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/import-export")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/tasks")
    public Result<Map<String, Object>> start(@RequestParam(defaultValue = "EXPORT") String type, HttpServletRequest request) {
        return Result.ok(taskService.start(type, UserContext.get(request)));
    }

    @GetMapping("/tasks")
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(taskService.list());
    }
}

