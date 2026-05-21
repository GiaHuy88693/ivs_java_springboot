package com.example.demo.repository;

import com.example.demo.dto.PageRequest;
import com.example.demo.model.Permission;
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
public class PermissionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Permission> permissionRowMapper = (rs, rowNum) -> Permission.builder()
            .id(rs.getLong("id"))
            .screenCode(rs.getString("screen_code"))
            .screenName(rs.getString("screen_name"))
            .module(rs.getString("module"))
            .description(rs.getString("description"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .build();

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public List<Permission> findAll(PageRequest pageRequest) {
        String sortColumn = toSafeUserSortColumn(pageRequest.getSortBy());
        String direction = "desc".equalsIgnoreCase(pageRequest.getSortDir()) ? "DESC" : "ASC";

        String sql = String.format(
                "SELECT * FROM permissions ORDER BY %s %s LIMIT ? OFFSET ?",
                sortColumn, direction);

        return jdbcTemplate.query(sql, permissionRowMapper, pageRequest.getSize(), pageRequest.getOffset());
    }

    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM permissions", Long.class);
        return count != null ? count : 0;
    }

    // Whitelist cột sort — không cho client truyền tên cột tùy tiện
    private String toSafeUserSortColumn(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "screen_code" -> "screen_code";
            case "screen_name" -> "screen_name";
            case "module" -> "module";
            case "description" -> "description";
            default -> "id";
        };
    }

    public Optional<Permission> findById(Long id) {
        String sql = "SELECT * FROM permissions WHERE id = ?";
        return jdbcTemplate.query(sql, permissionRowMapper, id)
                .stream().findFirst();
    }

    public Optional<Permission> findByScreenCode(String screenCode) {
        String sql = "SELECT * FROM permissions WHERE screen_code = ?";
        return jdbcTemplate.query(sql, permissionRowMapper, screenCode)
                .stream().findFirst();
    }

    public List<Permission> findByModule(String module) {
        String sql = "SELECT * FROM permissions WHERE module = ? ORDER BY screen_code";
        return jdbcTemplate.query(sql, permissionRowMapper, module);
    }

    /**
     * Lấy tất cả Permission mà một Group có.
     * JOIN qua bảng group_permissions.
     */
    public List<Permission> findByGroupId(Long groupId) {
        String sql = """
                SELECT p.*
                FROM permissions p
                JOIN group_permissions gp ON p.id = gp.permission_id
                WHERE gp.group_id = ?
                ORDER BY p.screen_code
                """;
        return jdbcTemplate.query(sql, permissionRowMapper, groupId);
    }

    /**
     * Lấy tất cả Permission của một User (gộp qua tất cả group user thuộc về).
     * Đây là query tổng hợp quyền quan trọng nhất của hệ thống.
     */
    public List<Permission> findByUserId(Long userId) {
        String sql = """
                SELECT DISTINCT p.*
                FROM permissions p
                JOIN group_permissions gp ON p.id = gp.permission_id
                JOIN user_groups ug        ON gp.group_id = ug.group_id
                WHERE ug.user_id = ?
                ORDER BY p.screen_code
                """;
        return jdbcTemplate.query(sql, permissionRowMapper, userId);
    }

    public boolean existsByScreenCode(String screenCode) {
        String sql = "SELECT COUNT(*) FROM permissions WHERE screen_code = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, screenCode);
        return count != null && count > 0;
    }

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    public Permission save(Permission permission) {
        String sql = """
                INSERT INTO permissions (screen_code, screen_name, module, description)
                VALUES (?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, permission.getScreenCode());
            ps.setString(2, permission.getScreenName());
            ps.setString(3, permission.getModule());
            ps.setString(4, permission.getDescription());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.longValue()).orElse(permission);
        }
        return permission;
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    public int update(Permission permission) {
        String sql = """
                UPDATE permissions
                SET screen_name = ?,
                    module      = ?,
                    description = ?
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql,
                permission.getScreenName(),
                permission.getModule(),
                permission.getDescription(),
                permission.getId());
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    public int deleteById(Long id) {
        // ON DELETE CASCADE sẽ tự xóa group_permissions liên quan
        return jdbcTemplate.update("DELETE FROM permissions WHERE id = ?", id);
    }
}