package com.example.pack_ai_gen_photos.processingjob;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ProcessingJobRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final RowMapper<ProcessingJob> JOB_MAPPER = (rs, rowNum) -> {
        Long batchId = rs.getObject("batch_id", Long.class);
        return new ProcessingJob()
                .setId(rs.getLong("id"))
                .setBatchId(batchId)
                .setPromptSnapshot(rs.getString("prompt_snapshot"))
                .setMode(rs.getString("mode"))
                .setTotalPhotos(rs.getObject("total_photos", Integer.class))
                .setStatus(rs.getString("status"))
                .setErrorMessage(rs.getString("error_message"));
    };

    public ProcessingJob create(Long batchId, String promptSnapshot, String mode, int totalPhotos) {
        String sql = """
                INSERT INTO processing_jobs (batch_id, prompt_snapshot, mode, total_photos, status)
                VALUES (:batchId, :promptSnapshot, :mode, :totalPhotos, 'pending')
                RETURNING *
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("batchId", batchId)
                .addValue("promptSnapshot", promptSnapshot)
                .addValue("mode", mode)
                .addValue("totalPhotos", totalPhotos);

        return jdbcTemplate.queryForObject(sql, params, JOB_MAPPER);
    }

    public Optional<ProcessingJob> findById(Long id) {
        String sql = """
                SELECT * FROM processing_jobs
                WHERE id = :id
                """;

        List<ProcessingJob> results = jdbcTemplate.query(sql, new MapSqlParameterSource("id", id), JOB_MAPPER);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }

    public void updateStatus(Long id, String status, String errorMessage) {
        String sql = """
                UPDATE processing_jobs
                SET status = :status, error_message = :errorMessage
                WHERE id = :id
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("status", status)
                .addValue("errorMessage", errorMessage);

        jdbcTemplate.update(sql, params);
    }
}
