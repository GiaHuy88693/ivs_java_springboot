package com.example.demo.repository;

import com.example.demo.model.GroupPermission;
import com.example.demo.model.GroupPermission.AccessLevel;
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
public class GroupPermissionRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<GroupPermission> groupPermissionRowMapper = (rs, rowNum) -> GroupPermission.builder()
            .id(rs.getLong("id"))
            .groupId(rs.getLong("group_id"))
            .permissionId(rs.getLong("permission_id"))
            .accessLevel(AccessLevel.valueOf(rs.getString("access_level")))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .build();

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public List<GroupPermission> findAll() {
        return jdbcTemplate.query("SELECT * FROM group_permissions ORDER BY id", groupPermissionRowMapper);
    }

    public Optional<GroupPermission> findById(Long id) {
        String sql = "SELECT * FROM group_permissions WHERE id = ?";
        return jdbcTemplate.query(sql, groupPermissionRowMapper, id)
                .stream().findFirst();
    }

    public List<GroupPermission> findByGroupId(Long groupId) {
        String sql = "SELECT * FROM group_permissions WHERE group_id = ?";
        return jdbcTemplate.query(sql, groupPermissionRowMapper, groupId);
    }

    public Optional<GroupPermission> findByGroupIdAndPermissionId(Long groupId, Long permissionId) {
        String sql = "SELECT * FROM group_permissions WHERE group_id = ? AND permission_id = ?";
        return jdbcTemplate.query(sql, groupPermissionRowMapper, groupId, permissionId)
                .stream().findFirst();
    }

    /**
     * Kiểm tra user có quyền trên màn hình cụ thể với access level tối thiểu.
     * Đây là query được gọi nhiều nhất — dùng trong PermissionInterceptor (Security
     * layer).
     *
     * Ví dụ: hasPermission(userId, "USER_MANAGEMENT", AccessLevel.EDIT)
     */
    public boolean hasPermission(Long userId, String screenCode, AccessLevel requiredLevel) {
        String sql = """
                SELECT COUNT(*)
                FROM group_permissions gp
                JOIN user_groups ug        ON gp.group_id      = ug.group_id
                JOIN permissions p         ON gp.permission_id = p.id
                WHERE ug.user_id    = ?
                  AND p.screen_code = ?
                  AND gp.access_level IN (%s)
                """;

        // VIEW chỉ cần VIEW. EDIT thì VIEW cũng đủ (VIEW ⊂ EDIT về quyền).
        String levels = switch (requiredLevel) {
            case VIEW -> "'VIEW','EDIT'";
            case EDIT -> "'EDIT'";
        };

        Integer count = jdbcTemplate.queryForObject(
                String.format(sql, levels),
                Integer.class, userId, screenCode);
        return count != null && count > 0;
    }

    public boolean existsByGroupIdAndPermissionId(Long groupId, Long permissionId) {
        String sql = "SELECT COUNT(*) FROM group_permissions WHERE group_id = ? AND permission_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, groupId, permissionId);
        return count != null && count > 0;
    }

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    public GroupPermission save(Long groupId, Long permissionId, AccessLevel accessLevel) {
        String sql = """
                INSERT INTO group_permissions (group_id, permission_id, access_level)
                VALUES (?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, groupId);
            ps.setLong(2, permissionId);
            ps.setString(3, accessLevel.name());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.longValue()).orElseThrow();
        }
        return findByGroupIdAndPermissionId(groupId, permissionId).orElseThrow();
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    /** Thay đổi access level (VIEW <-> EDIT) cho một group-permission */
    public int updateAccessLevel(Long groupId, Long permissionId, AccessLevel newLevel) {
        String sql = """
                UPDATE group_permissions
                SET access_level = ?
                WHERE group_id = ? AND permission_id = ?
                """;
        return jdbcTemplate.update(sql, newLevel.name(), groupId, permissionId);
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM group_permissions WHERE id = ?", id);
    }

    public int deleteByGroupIdAndPermissionId(Long groupId, Long permissionId) {
        return jdbcTemplate.update(
                "DELETE FROM group_permissions WHERE group_id = ? AND permission_id = ?",
                groupId, permissionId);
    }

    /** Xóa tất cả permission của một group (dùng khi xóa group) */
    public int deleteAllByGroupId(Long groupId) {
        return jdbcTemplate.update("DELETE FROM group_permissions WHERE group_id = ?", groupId);
    }
}