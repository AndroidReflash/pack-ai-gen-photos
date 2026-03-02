package com.example.pack_ai_gen_photos.originalphoto;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class OriginalPhotoRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final RowMapper<OriginalPhoto> PHOTO_MAPPER = (rs, rowNum) -> new OriginalPhoto()
            .setId(rs.getLong("id"))
            .setBatchId(rs.getLong("batch_id"))
            .setFilename(rs.getString("filename"))
            .setFilePath(rs.getString("file_path"))
            .setSize(rs.getObject("size", Long.class));

    public OriginalPhoto create(Long batchId, String filename, String filePath, Long size) {
        String sql = """
                INSERT INTO original_photos (batch_id, filename, file_path, size)
                VALUES (:batchId, :filename, :filePath, :size)
                RETURNING *
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("batchId", batchId)
                .addValue("filename", filename)
                .addValue("filePath", filePath)
                .addValue("size", size);

        return jdbcTemplate.queryForObject(sql, params, PHOTO_MAPPER);
    }

    public Optional<OriginalPhoto> findById(Long id) {
        String sql = """
                SELECT * FROM original_photos
                WHERE id = :id
                """;

        List<OriginalPhoto> results = jdbcTemplate.query(sql, new MapSqlParameterSource("id", id), PHOTO_MAPPER);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }

    public List<OriginalPhoto> findByBatchId(Long batchId) {
        String sql = """
                SELECT * FROM original_photos
                WHERE batch_id = :batchId
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, new MapSqlParameterSource("batchId", batchId), PHOTO_MAPPER);
    }

    public List<OriginalPhoto> findByIds(List<Long> ids) {
        String sql = """
                SELECT * FROM original_photos
                WHERE id IN (:ids)
                ORDER BY id
                """;

        return jdbcTemplate.query(sql, new MapSqlParameterSource("ids", ids), PHOTO_MAPPER);
    }
}
