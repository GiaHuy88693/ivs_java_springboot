package com.example.demo.repository;

import com.example.demo.dto.PageRequest;
import com.example.demo.model.User;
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
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    // ----------------------------------------------------------------
    // RowMapper — map ResultSet -> User POJO
    // ----------------------------------------------------------------
    private final RowMapper<User> userRowMapper = (rs, rowNum) -> User.builder()
            .id(rs.getLong("id"))
            .username(rs.getString("username"))
            .email(rs.getString("email"))
            .password(rs.getString("password"))
            .fullName(rs.getString("full_name"))
            .isActive(rs.getBoolean("is_active"))
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .updatedAt(rs.getTimestamp("updated_at").toLocalDateTime())
            .build();

    // ----------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------

    public List<User> findAllPaged(PageRequest pageRequest) {
        String sortColumn = toSafeUserSortColumn(pageRequest.getSortBy());
        String direction = "desc".equalsIgnoreCase(pageRequest.getSortDir()) ? "DESC" : "ASC";

        String sql = String.format(
                "SELECT * FROM users ORDER BY %s %s LIMIT ? OFFSET ?",
                sortColumn, direction);

        return jdbcTemplate.query(sql, userRowMapper, pageRequest.getSize(), pageRequest.getOffset());
    }

    public long countAll() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Long.class);
        return count != null ? count : 0;
    }

    // Whitelist cột sort — không cho client truyền tên cột tùy tiện
    private String toSafeUserSortColumn(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "username" -> "username";
            case "email" -> "email";
            case "full_name" -> "full_name";
            case "is_active" -> "is_active";
            default -> "id";
        };
    }

    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        return jdbcTemplate.query(sql, userRowMapper, id)
                .stream().findFirst();
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        return jdbcTemplate.query(sql, userRowMapper, username)
                .stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        return jdbcTemplate.query(sql, userRowMapper, email)
                .stream().findFirst();
    }

    public List<User> findByIsActive(boolean isActive) {
        String sql = "SELECT * FROM users WHERE is_active = ? ORDER BY id";
        return jdbcTemplate.query(sql, userRowMapper, isActive);
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    // ----------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------

    public User save(User user) {
        String sql = """
                INSERT INTO users (username, email, password, full_name, is_active)
                VALUES (?, ?, ?, ?, ?)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getFullName());
            ps.setBoolean(5, Boolean.TRUE.equals(user.getIsActive()));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            return findById(key.longValue()).orElse(user);
        }
        return user;
    }

    // ----------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------

    public int update(User user) {
        String sql = """
                UPDATE users
                SET email     = ?,
                    full_name = ?,
                    is_active = ?
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql,
                user.getEmail(),
                user.getFullName(),
                user.getIsActive(),
                user.getId());
    }

    public int updatePassword(Long id, String newHashedPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        return jdbcTemplate.update(sql, newHashedPassword, id);
    }

    // ----------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM users WHERE id = ?", id);
    }
}