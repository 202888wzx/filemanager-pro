package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.security.CurrentUser;
import com.filemanager.pro.security.UserContext;
import com.filemanager.pro.service.AuditService;
import com.filemanager.pro.service.FileService;
import javax.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class FileController {
    private final FileService fileService;
    private final AuditService auditService;

    public FileController(FileService fileService, AuditService auditService) {
        this.fileService = fileService;
        this.auditService = auditService;
    }

    @PostMapping("/files/upload")
    public Result<Map<String, Object>> upload(@RequestParam MultipartFile file, @RequestParam(required = false) Long folderId, HttpServletRequest request) throws Exception {
        CurrentUser user = UserContext.get(request);
        Map<String, Object> result = fileService.upload(file, folderId, user);
        auditService.log(user, request, "UPLOAD", file.getOriginalFilename(), true, "upload success");
        return Result.ok(result);
    }

    @GetMapping("/files")
    public Result<List<Map<String, Object>>> files(@RequestParam(required = false) String keyword, @RequestParam(required = false) Boolean deleted, HttpServletRequest request) {
        return Result.ok(fileService.list(keyword, deleted, UserContext.get(request)));
    }

    @GetMapping("/files/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, HttpServletRequest request) throws Exception {
        CurrentUser user = UserContext.get(request);
        Map<String, Object> file = fileService.detail(id, user);
        Resource resource = fileService.download(id, user);
        String name = URLEncoder.encode((String) file.get("ORIGINAL_NAME"), StandardCharsets.UTF_8.name());
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + name)
            .body(resource);
    }

    @PutMapping("/files/{id}/rename")
    public Result<Void> rename(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        fileService.rename(id, body.get("name"), UserContext.get(request));
        return Result.ok();
    }

    @PutMapping("/files/{id}/move")
    public Result<Void> move(@PathVariable Long id, @RequestBody Map<String, Long> body, HttpServletRequest request) {
        fileService.move(id, body.get("folderId"), UserContext.get(request));
        return Result.ok();
    }

    @DeleteMapping("/files/{id}")
    public Result<Void> trash(@PathVariable Long id, HttpServletRequest request) {
        fileService.trash(id, UserContext.get(request));
        return Result.ok();
    }

    @PutMapping("/files/{id}/restore")
    public Result<Void> restore(@PathVariable Long id, HttpServletRequest request) {
        fileService.restore(id, UserContext.get(request));
        return Result.ok();
    }

    @DeleteMapping("/files/{id}/purge")
    public Result<Void> purge(@PathVariable Long id, HttpServletRequest request) throws Exception {
        fileService.purge(id, UserContext.get(request));
        return Result.ok();
    }

    @GetMapping("/folders")
    public Result<List<Map<String, Object>>> folders() {
        return Result.ok(fileService.folders());
    }

    @PostMapping("/folders")
    public Result<Map<String, Object>> createFolder(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Number parent = (Number) body.getOrDefault("parentId", 0);
        return Result.ok(fileService.createFolder(parent.longValue(), (String) body.get("name"), UserContext.get(request)));
    }
}

