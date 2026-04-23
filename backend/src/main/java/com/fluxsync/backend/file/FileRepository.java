package com.fluxsync.backend.file;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FileRepository {
    private final JdbcTemplate jdbcTemplate;

    public FileRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long save(String owner, String fileName, String objectKey, long sizeBytes, String etag) {
        jdbcTemplate.update(
                "INSERT INTO file_metadata(owner,file_name,object_key,size_bytes,etag) VALUES(?,?,?,?,?)",
                owner, fileName, objectKey, sizeBytes, etag
        );
        return jdbcTemplate.queryForObject("SELECT MAX(id) FROM file_metadata", Long.class);
    }

    public List<FileMetadata> listByOwner(String owner) {
        return jdbcTemplate.query(
                "SELECT id, owner, file_name, object_key, size_bytes, etag, created_at FROM file_metadata WHERE owner = ? ORDER BY id DESC",
                (rs, rowNum) -> new FileMetadata(
                        rs.getLong("id"),
                        rs.getString("owner"),
                        rs.getString("file_name"),
                        rs.getString("object_key"),
                        rs.getLong("size_bytes"),
                        rs.getString("etag"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ),
                owner
        );
    }

    public int deleteByIdAndOwner(long id, String owner) {
        return jdbcTemplate.update("DELETE FROM file_metadata WHERE id = ? AND owner = ?", id, owner);
    }
}
