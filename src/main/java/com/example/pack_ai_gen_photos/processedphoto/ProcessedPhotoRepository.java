package com.example.pack_ai_gen_photos.processedphoto;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ProcessedPhotoRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final RowMapper<ProcessedPhoto> PHOTO_MAPPER = (rs, rowNum) -> new ProcessedPhoto()
            .setId(rs.getLong("id"))
            .setOriginalPhotoId(rs.getLong("original_photo_id"))
            .setJobId(rs.getLong("job_id"))
            .setProjectId(rs.getLong("project_id"))
            .setProcessedFilePath(rs.getString("processed_file_path"))
            .setThumbnailFilePath(rs.getString("thumbnail_file_path"))
            .setSuccess(rs.getBoolean("success"))
            .setSize(rs.getObject("size", Long.class));

    public ProcessedPhoto create(Long originalPhotoId, Long jobId, Long projectId,
                                  String processedFilePath, String thumbnailFilePath,
                                  boolean success, Long size) {
        String sql = """
                INSERT INTO processed_photos (original_photo_id, job_id, project_id,
                    processed_file_path, thumbnail_file_path, success, size)
                VALUES (:originalPhotoId, :jobId, :projectId,
                    :processedFilePath, :thumbnailFilePath, :success, :size)
                RETURNING *
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("originalPhotoId", originalPhotoId)
                .addValue("jobId", jobId)
                .addValue("projectId", projectId)
                .addValue("processedFilePath", processedFilePath)
                .addValue("thumbnailFilePath", thumbnailFilePath)
                .addValue("success", success)
                .addValue("size", size);

        return jdbcTemplate.queryForObject(sql, params, PHOTO_MAPPER);
    }

    public Optional<ProcessedPhoto> findById(Long id) {
        String sql = """
                SELECT * FROM processed_photos
                WHERE id = :id
                """;

        List<ProcessedPhoto> results = jdbcTemplate.query(sql, new MapSqlParameterSource("id", id), PHOTO_MAPPER);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }

    public List<ProcessedPhoto> findByProjectId(Long projectId, Boolean success, int offset, int limit) {
        StringBuilder sql = new StringBuilder("""
                SELECT * FROM processed_photos
                WHERE project_id = :projectId
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("projectId", projectId);

        if (success != null) {
            sql.append(" AND success = :success");
            params.addValue("success", success);
        }

        sql.append(" ORDER BY id DESC LIMIT :limit OFFSET :offset");
        params.addValue("limit", limit);
        params.addValue("offset", offset);

        return jdbcTemplate.query(sql.toString(), params, PHOTO_MAPPER);
    }

    public long countByProjectId(Long projectId, Boolean success) {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*) FROM processed_photos
                WHERE project_id = :projectId
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("projectId", projectId);

        if (success != null) {
            sql.append(" AND success = :success");
            params.addValue("success", success);
        }

        return jdbcTemplate.queryForObject(sql.toString(), params, Long.class);
    }

    public int countByJobId(Long jobId) {
        String sql = """
                SELECT COUNT(*) FROM processed_photos
                WHERE job_id = :jobId
                """;

        return jdbcTemplate.queryForObject(sql, new MapSqlParameterSource("jobId", jobId), Integer.class);
    }

    public int countByJobIdAndSuccess(Long jobId, boolean success) {
        String sql = """
                SELECT COUNT(*) FROM processed_photos
                WHERE job_id = :jobId AND success = :success
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("jobId", jobId)
                .addValue("success", success);

        return jdbcTemplate.queryForObject(sql, params, Integer.class);
    }

    public List<Long> findIdsByJobId(Long jobId) {
        String sql = """
                SELECT id FROM processed_photos
                WHERE job_id = :jobId
                ORDER BY id
                """;

        return jdbcTemplate.queryForList(sql, new MapSqlParameterSource("jobId", jobId), Long.class);
    }

    public void delete(Long id) {
        String sql = """
                DELETE FROM processed_photos
                WHERE id = :id
                """;

        jdbcTemplate.update(sql, new MapSqlParameterSource("id", id));
    }

    public void deleteByUserId(Long userId) {
        String sql = """
                DELETE FROM processed_photos
                WHERE project_id IN (SELECT id FROM projects WHERE user_id = :userId)
                """;

        jdbcTemplate.update(sql, new MapSqlParameterSource("userId", userId));
    }
}
