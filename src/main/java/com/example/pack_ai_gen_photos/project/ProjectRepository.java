package com.example.pack_ai_gen_photos.project;

import java.sql.Array;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ProjectRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final RowMapper<Project> PROJECT_MAPPER = (rs, rowNum) -> {
        Array sqlArray = rs.getArray("tags");
        String[] tags = sqlArray != null ? (String[]) sqlArray.getArray() : new String[0];

        return new Project()
                .setId(rs.getLong("id"))
                .setUserId(rs.getLong("user_id"))
                .setName(rs.getString("name"))
                .setDescription(rs.getString("description"))
                .setTags(tags)
                .setDeleted(rs.getBoolean("deleted"));
    };

    public Project create(Long userId, String name, String description, String[] tags) {
        String sql = """
                INSERT INTO projects (user_id, name, description, tags)
                VALUES (:userId, :name, :description, :tags::text[])
                RETURNING *
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("name", name)
                .addValue("description", description)
                .addValue("tags", tags != null ? "{" + String.join(",", tags) + "}" : null);

        return jdbcTemplate.queryForObject(sql, params, PROJECT_MAPPER);
    }

    public Optional<Project> findById(Long id) {
        String sql = """
                SELECT * FROM projects
                WHERE id = :id AND deleted = false
                """;

        List<Project> results = jdbcTemplate.query(sql, new MapSqlParameterSource("id", id), PROJECT_MAPPER);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.getFirst());
    }

    public List<Project> findByUserId(Long userId, String search, String[] tags, int offset, int limit) {
        StringBuilder sql = new StringBuilder("""
                SELECT * FROM projects
                WHERE user_id = :userId AND deleted = false
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        if (search != null && !search.isBlank()) {
            sql.append(" AND (name ILIKE :search OR description ILIKE :search)");
            params.addValue("search", "%" + search + "%");
        }

        if (tags != null && tags.length > 0) {
            sql.append(" AND tags && :tags::text[]");
            params.addValue("tags", "{" + String.join(",", tags) + "}");
        }

        sql.append(" ORDER BY id DESC LIMIT :limit OFFSET :offset");
        params.addValue("limit", limit);
        params.addValue("offset", offset);

        return jdbcTemplate.query(sql.toString(), params, PROJECT_MAPPER);
    }

    public long countByUserId(Long userId, String search, String[] tags) {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*) FROM projects
                WHERE user_id = :userId AND deleted = false
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId", userId);

        if (search != null && !search.isBlank()) {
            sql.append(" AND (name ILIKE :search OR description ILIKE :search)");
            params.addValue("search", "%" + search + "%");
        }

        if (tags != null && tags.length > 0) {
            sql.append(" AND tags && :tags::text[]");
            params.addValue("tags", "{" + String.join(",", tags) + "}");
        }

        return jdbcTemplate.queryForObject(sql.toString(), params, Long.class);
    }

    public void softDelete(Long id) {
        String sql = """
                UPDATE projects SET deleted = true
                WHERE id = :id
                """;

        jdbcTemplate.update(sql, new MapSqlParameterSource("id", id));
    }

    public void softDeleteByUserId(Long userId) {
        String sql = """
                UPDATE projects SET deleted = true
                WHERE user_id = :userId
                """;

        jdbcTemplate.update(sql, new MapSqlParameterSource("userId", userId));
    }
}
