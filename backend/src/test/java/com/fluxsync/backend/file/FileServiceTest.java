package com.fluxsync.backend.file;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FileServiceTest {

    @Test
    void shouldGenerateUploadKeyAndUrl() {
        FileService service = new FileService(new FileRepository(new org.springframework.jdbc.core.JdbcTemplate(new org.springframework.jdbc.datasource.DriverManagerDataSource("jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", ""))));
        Map<String, String> result = service.initUpload("admin", "a.txt");
        assertTrue(result.get("objectKey").contains("admin/"));
        assertTrue(result.get("uploadUrl").contains("fluxsync"));
    }
}
