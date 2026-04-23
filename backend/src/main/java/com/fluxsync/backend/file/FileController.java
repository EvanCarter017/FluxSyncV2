package com.fluxsync.backend.file;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload-init")
    public ResponseEntity<Map<String, String>> uploadInit(@RequestHeader("X-User-Id") String userId,
                                                          @RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(fileService.initUpload(userId, payload.getOrDefault("fileName", "unnamed")));
    }

    @PostMapping("/upload-complete")
    public ResponseEntity<Map<String, Object>> uploadComplete(@RequestHeader("X-User-Id") String userId,
                                                              @RequestBody Map<String, Object> payload) {
        long id = fileService.completeUpload(
                userId,
                String.valueOf(payload.getOrDefault("fileName", "unnamed")),
                String.valueOf(payload.getOrDefault("objectKey", "")),
                Long.parseLong(String.valueOf(payload.getOrDefault("sizeBytes", 0))),
                String.valueOf(payload.getOrDefault("etag", ""))
        );
        return ResponseEntity.ok(Map.of("id", id, "status", "stored"));
    }

    @GetMapping
    public ResponseEntity<List<FileMetadata>> list(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(fileService.list(userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@RequestHeader("X-User-Id") String userId,
                                                      @PathVariable long id) {
        return fileService.delete(userId, id)
                ? ResponseEntity.ok(Map.of("status", "deleted"))
                : ResponseEntity.status(404).body(Map.of("status", "not_found"));
    }
}
