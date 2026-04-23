package com.fluxsync.backend.file;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FileService {
    private final FileRepository repository;

    public FileService(FileRepository repository) {
        this.repository = repository;
    }

    public Map<String, String> initUpload(String owner, String fileName) {
        String objectKey = owner + "/" + UUID.randomUUID() + "-" + fileName;
        String uploadUrl = "http://minio:9000/fluxsync/" + objectKey;
        return Map.of("objectKey", objectKey, "uploadUrl", uploadUrl);
    }

    public long completeUpload(String owner, String fileName, String objectKey, long sizeBytes, String etag) {
        return repository.save(owner, fileName, objectKey, sizeBytes, etag);
    }

    public List<FileMetadata> list(String owner) {
        return repository.listByOwner(owner);
    }

    public boolean delete(String owner, long id) {
        return repository.deleteByIdAndOwner(id, owner) > 0;
    }
}
