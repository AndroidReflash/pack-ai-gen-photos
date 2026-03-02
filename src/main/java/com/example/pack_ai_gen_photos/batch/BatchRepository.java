package com.example.pack_ai_gen_photos.batch;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class BatchRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final RowMapper<Batch> BATCH_MAPPER = (rs, rowNum) -> new Batch()
            .setId(rs.getLong("id"))
            .setUserId(rs.getLong("user_id"))
            .setName(rs.getString("name"))
            .setDeleted(rs.getBoolean("deleted"));

    public Batch create(Long userId, String name) {
        String sql = """
                INSERT INTO batches (user_id, name)
                VALUES (:userId, :name)
                RETURNING *
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("name", name);

        return jdbcTemplate.queryForObject(sql, params, BATCH_MAPPER);
    }

    public Optional<Batch> findById(Long id) {
        String sql = """
                SELECT * FROM batches
                WHERE id = :id
                """;

        List<Batch> results = jdbcTemplate.query(sql, new MapSqlParameterSource("id", id), BATCH_MAPPER);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }
}
