package com.filemanager.pro.service;

import com.filemanager.pro.ApiException;
import com.filemanager.pro.config.AppProperties;
import com.filemanager.pro.security.CurrentUser;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {
    private final JdbcTemplate jdbc;
    private final AppProperties properties;

    public FileService(JdbcTemplate jdbc, AppProperties properties) {
        this.jdbc = jdbc;
        this.properties = properties;
    }

    public Map<String, Object> upload(MultipartFile file, Long folderId, CurrentUser user) throws Exception {
        if (file.isEmpty()) {
            throw new ApiException("File is empty");
        }
        if (file.getSize() > properties.getMaxSizeMb() * 1024 * 1024) {
            throw new ApiException("File exceeds size limit");
        }
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "upload.bin" : file.getOriginalFilename());
        if (original.contains("..")) {
            throw new ApiException("Illegal file name");
        }
        String ext = extension(original);
        if (!properties.getAllowedExtensions().contains(ext.toLowerCase())) {
            throw new ApiException("Unsupported file type: " + ext);
        }
        Path root = safeRoot(properties.getPath());
        Files.createDirectories(root);
        String stored = UUID.randomUUID().toString() + (ext.isEmpty() ? "" : "." + ext);
        Path target = root.resolve(stored).normalize();
        if (!target.startsWith(root)) {
            throw new ApiException("Illegal storage path");
        }
        Files.copy(file.getInputStream(), target);
        String md5 = md5(target);
        jdbc.update("INSERT INTO file_record(folder_id, owner_id, original_name, stored_name, storage_path, file_ext, content_type, size_bytes, md5, original_path) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            folderId == null ? 0 : folderId, user.id(), original, stored, target.toString(), ext,
            file.getContentType(), file.getSize(), md5, folderPath(folderId));
        Long id = jdbc.queryForObject("SELECT MAX(id) FROM file_record", Long.class);
        return detail(id, user);
    }

    public List<Map<String, Object>> list(String keyword, Boolean deleted, CurrentUser user) {
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        boolean isDeleted = Boolean.TRUE.equals(deleted);
        if (user.admin()) {
            return jdbc.queryForList("SELECT * FROM file_record WHERE deleted = ? AND original_name LIKE ? ORDER BY id DESC LIMIT 200", isDeleted, like);
        }
        return jdbc.queryForList("SELECT * FROM file_record WHERE owner_id = ? AND deleted = ? AND original_name LIKE ? ORDER BY id DESC LIMIT 200",
            user.id(), isDeleted, like);
    }

    public Map<String, Object> detail(Long id, CurrentUser user) {
        return jdbc.queryForList("SELECT * FROM file_record WHERE id = ?", id).stream()
            .filter(row -> user.admin() || ((Number) row.get("OWNER_ID")).longValue() == user.id())
            .findFirst().orElseThrow(() -> new ApiException("File not found or forbidden"));
    }

    public Resource download(Long id, CurrentUser user) {
        Map<String, Object> file = detail(id, user);
        Path path = Paths.get((String) file.get("STORAGE_PATH")).normalize();
        if (!Files.exists(path)) {
            throw new ApiException("Physical file not found");
        }
        return new FileSystemResource(path);
    }

    public void rename(Long id, String name, CurrentUser user) {
        detail(id, user);
        jdbc.update("UPDATE file_record SET original_name = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?", name, id);
    }

    public void move(Long id, Long folderId, CurrentUser user) {
        detail(id, user);
        jdbc.update("UPDATE file_record SET folder_id = ?, original_path = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
            folderId == null ? 0 : folderId, folderPath(folderId), id);
    }

    public void trash(Long id, CurrentUser user) {
        detail(id, user);
        jdbc.update("UPDATE file_record SET deleted = TRUE, deleted_at = CURRENT_TIMESTAMP WHERE id = ?", id);
    }

    public void restore(Long id, CurrentUser user) {
        detail(id, user);
        jdbc.update("UPDATE file_record SET deleted = FALSE, deleted_at = NULL WHERE id = ?", id);
    }

    public void purge(Long id, CurrentUser user) throws Exception {
        Map<String, Object> file = detail(id, user);
        Files.deleteIfExists(Paths.get((String) file.get("STORAGE_PATH")));
        jdbc.update("DELETE FROM file_record WHERE id = ?", id);
    }

    public List<Map<String, Object>> folders() {
        return jdbc.queryForList("SELECT * FROM file_folder ORDER BY parent_id, id");
    }

    public Map<String, Object> createFolder(Long parentId, String name, CurrentUser user) {
        jdbc.update("INSERT INTO file_folder(parent_id, name, owner_id) VALUES (?, ?, ?)", parentId == null ? 0 : parentId, name, user.id());
        Long id = jdbc.queryForObject("SELECT MAX(id) FROM file_folder", Long.class);
        return jdbc.queryForMap("SELECT * FROM file_folder WHERE id = ?", id);
    }

    public String storageSummary() {
        Path root = safeRoot(properties.getPath());
        try {
            Files.createDirectories(root);
            return "path=" + root.toAbsolutePath() + ", usable=" + root.toFile().getUsableSpace() + ", total=" + root.toFile().getTotalSpace();
        } catch (Exception ex) {
            return ex.getMessage();
        }
    }

    private Path safeRoot(String configured) {
        return Paths.get(configured).toAbsolutePath().normalize();
    }

    private String extension(String name) {
        int index = name.lastIndexOf('.');
        return index < 0 ? "" : name.substring(index + 1);
    }

    private String md5(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        byte[] buffer = new byte[8192];
        try (InputStream in = Files.newInputStream(path)) {
            int read;
            while ((read = in.read(buffer)) >= 0) {
                digest.update(buffer, 0, read);
            }
        }
        byte[] bytes = digest.digest();
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            builder.append(String.format("%02x", b));
        }
        return builder.toString();
    }

    private String folderPath(Long folderId) {
        if (folderId == null || folderId == 0) {
            return "/";
        }
        return jdbc.queryForList("SELECT name FROM file_folder WHERE id = ?", folderId).stream()
            .findFirst().map(row -> "/" + row.get("NAME")).orElse("/");
    }
}
