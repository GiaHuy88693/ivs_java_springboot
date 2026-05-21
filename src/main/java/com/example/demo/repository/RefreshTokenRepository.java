package com.example.demo.repository;

import com.example.demo.model.RefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<RefreshToken> rowMapper = (rs, rowNum) -> RefreshToken.builder()
            .id(rs.getLong("id"))
            .userId(rs.getLong("user_id"))
            .token(rs.getString("token"))
            .expiredAt(rs.getTimestamp("expired_at").toLocalDateTime())
            .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
            .build();

    public Optional<RefreshToken> findByToken(String token) {
        String sql = "SELECT * FROM refresh_tokens WHERE token = ?";
        return jdbcTemplate.query(sql, rowMapper, token).stream().findFirst();
    }

    public void save(Long userId, String token, long expirationMs) {
        // Xóa token cũ của user trước khi lưu mới (mỗi user chỉ giữ 1 refresh token)
        deleteByUserId(userId);

        String sql = """
                INSERT INTO refresh_tokens (user_id, token, expired_at)
                VALUES (?, ?, DATE_ADD(NOW(), INTERVAL ? SECOND))
                """;
        jdbcTemplate.update(sql, userId, token, expirationMs / 1000);
    }

    public void deleteByToken(String token) {
        jdbcTemplate.update("DELETE FROM refresh_tokens WHERE token = ?", token);
    }

    public void deleteByUserId(Long userId) {
        jdbcTemplate.update("DELETE FROM refresh_tokens WHERE user_id = ?", userId);
    }
}