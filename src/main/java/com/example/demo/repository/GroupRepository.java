package com.example.demo.repository;

import com.example.demo.dto.PageRequest;
import com.example.demo.model.Group;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class GroupRepository {

    private final JdbcTemplate jdbcTemplate;

    // ----------------------------------------------------------------
    // RowMapper — lưu ý tên bảng là `groups` (reserved word, dùng backtick trong
    // SQL)
    // ----------------------------------------------------------------
    private final RowMapper<Group> groupRowMapper = (rs, rowNum) -> Group.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .description(rs.getString("description"))
            .isActive(rs.getBoolean("is_active"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build();

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public List<Group> findAll(PageRequest pageRequest) {
        String sortColumn = toSafeUserSortColumn(pageRequest.getSortBy());
        String direction = "desc".equalsIgnoreCase(pageRequest.getSortDir()) ? "DESC" : "ASC";

        String sql = String.format(
                "SELECT * FROM `groups` ORDER BY %s %s LIMIT ? OFFSET ?",
                sortColumn, direction);

        return jdbcTemplate.query(sql, groupRowMapper, pageRequest.getSize(), pageRequest.getOffset());
    }

    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM `groups`", Long.class);
        return count != null ? count : 0;
    }

    // Whitelist cột sort — không cho client truyền tên cột tùy tiện
    private String toSafeUserSortColumn(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "name" -> "name";
            case "description" -> "description";
            case "is_active" -> "is_active";
            default -> "id";
        };
    }

    public Optional<Group> findById(Long id) {
        String sql = "SELECT * FROM `groups` WHERE id = ?";
        return jdbcTemplate.query(sql, groupRowMapper, id)
                .stream().findFirst();
    }

    public Optional<Group> findByName(String name) {
        String sql = "SELECT * FROM `groups` WHERE name = ?";
        return jdbcTemplate.query(sql, groupRowMapper, name)
                .stream().findFirst();
    }

    public List<Group> findByIsActive(boolean isActive) {
        String sql = "SELECT * FROM `groups` WHERE is_active = ? ORDER BY name";
        return jdbcTemplate.query(sql, groupRowMapper, isActive);
    }

    /**
     * Lấy tất cả Group mà một User đang thuộc về.
     * JOIN qua bảng user_groups.
     */
    public List<Group> findByUserId(Long userId) {
        String sql = """
                SELECT g.*
                FROM `groups` g
                JOIN user_groups ug ON g.id = ug.group_id
                WHERE ug.user_id = ?
                ORDER BY g.name
                """;
        return jdbcTemplate.query(sql, groupRowMapper, userId);
    }

    public boolean existsByName(String name) {
        String sql = "SELECT COUNT(*) FROM `groups` WHERE name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name);
        return count != null && count > 0;
    }

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    public Group save(Group group) {
        String sql = """
                INSERT INTO `groups` (name, description, is_active)
                VALUES (?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, group.getName());
            ps.setString(2, group.getDescription());
            ps.setBoolean(3, Boolean.TRUE.equals(group.getIsActive()));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.longValue()).orElse(group);
        }
        return group;
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    public int update(Group group) {
        String sql = """
                UPDATE `groups`
                SET name        = ?,
                    description = ?,
                    is_active   = ?
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql,
                group.getName(),
                group.getDescription(),
                group.getIsActive(),
                group.getId());
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    public int deleteById(Long id) {
        // ON DELETE CASCADE sẽ tự xóa user_groups & group_permissions liên quan
        return jdbcTemplate.update("DELETE FROM `groups` WHERE id = ?", id);
    }
}