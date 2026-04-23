package com.fluxsync.backend.file;

import java.time.LocalDateTime;

public record FileMetadata(
        Long id,
        String owner,
        String fileName,
        String objectKey,
        long sizeBytes,
        String etag,
        LocalDateTime createdAt
) {
}
