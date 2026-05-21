package com.example.demo.repository;

import com.example.demo.model.UserGroup;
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
public class UserGroupRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<UserGroup> userGroupRowMapper = (rs, rowNum) -> UserGroup.builder()
            .id(rs.getLong("id"))
            .userId(rs.getLong("user_id"))
            .groupId(rs.getLong("group_id"))
            .joinedAt(rs.getTimestamp("joined_at").toLocalDateTime())
            .build();

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public List<UserGroup> findAll() {
        return jdbcTemplate.query("SELECT * FROM user_groups ORDER BY id", userGroupRowMapper);
    }

    public Optional<UserGroup> findById(Long id) {
        String sql = "SELECT * FROM user_groups WHERE id = ?";
        return jdbcTemplate.query(sql, userGroupRowMapper, id)
                .stream().findFirst();
    }

    public List<UserGroup> findByUserId(Long userId) {
        String sql = "SELECT * FROM user_groups WHERE user_id = ?";
        return jdbcTemplate.query(sql, userGroupRowMapper, userId);
    }

    public List<UserGroup> findByGroupId(Long groupId) {
        String sql = "SELECT * FROM user_groups WHERE group_id = ?";
        return jdbcTemplate.query(sql, userGroupRowMapper, groupId);
    }

    public Optional<UserGroup> findByUserIdAndGroupId(Long userId, Long groupId) {
        String sql = "SELECT * FROM user_groups WHERE user_id = ? AND group_id = ?";
        return jdbcTemplate.query(sql, userGroupRowMapper, userId, groupId)
                .stream().findFirst();
    }

    public boolean existsByUserIdAndGroupId(Long userId, Long groupId) {
        String sql = "SELECT COUNT(*) FROM user_groups WHERE user_id = ? AND group_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, groupId);
        return count != null && count > 0;
    }

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    /**
     * Thêm user vào group. Nếu đã tồn tại sẽ throw DataIntegrityViolationException
     * (do UNIQUE constraint uq_user_groups), nên hãy kiểm tra
     * existsByUserIdAndGroupId trước.
     */
    public UserGroup save(Long userId, Long groupId) {
        String sql = "INSERT INTO user_groups (user_id, group_id) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, userId);
            ps.setLong(2, groupId);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.longValue()).orElseThrow();
        }
        return findByUserIdAndGroupId(userId, groupId).orElseThrow();
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM user_groups WHERE id = ?", id);
    }

    /** Xóa user khỏi một group cụ thể */
    public int deleteByUserIdAndGroupId(Long userId, Long groupId) {
        return jdbcTemplate.update(
                "DELETE FROM user_groups WHERE user_id = ? AND group_id = ?",
                userId, groupId);
    }

    /** Xóa user khỏi tất cả group (dùng khi xóa user) */
    public int deleteAllByUserId(Long userId) {
        return jdbcTemplate.update("DELETE FROM user_groups WHERE user_id = ?", userId);
    }

    /** Xóa tất cả user khỏi một group (dùng khi xóa group) */
    public int deleteAllByGroupId(Long groupId) {
        return jdbcTemplate.update("DELETE FROM user_groups WHERE group_id = ?", groupId);
    }
}