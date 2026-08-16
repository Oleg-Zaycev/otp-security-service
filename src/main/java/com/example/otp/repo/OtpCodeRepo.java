package com.example.otp.repo;

import com.example.otp.model.OtpCode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OtpCodeRepo {

    private final JdbcTemplate jdbc;

    private static final RowMapper<OtpCode> MAPPER = (rs, n) -> new OtpCode(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("operation_id"),
            rs.getString("code"),
            rs.getString("status"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("expires_at").toLocalDateTime());

    public OtpCodeRepo(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void save(int userId, String operationId, String code, LocalDateTime expiresAt) {
        jdbc.update(
                "INSERT INTO otp_codes (user_id, operation_id, code, status, created_at, expires_at) " +
                        "VALUES (?, ?, ?, 'ACTIVE', NOW(), ?)",
                userId, operationId, code, Timestamp.valueOf(expiresAt));
    }

    public Optional<OtpCode> findActive(int userId, String operationId) {
        List<OtpCode> list = jdbc.query(
                "SELECT id, user_id, operation_id, code, status, created_at, expires_at " +
                        "FROM otp_codes WHERE user_id = ? AND operation_id = ? AND status = 'ACTIVE'",
                MAPPER, userId, operationId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public void markUsed(int id) {
        jdbc.update("UPDATE otp_codes SET status = 'USED' WHERE id = ?", id);
    }

    public int expireOutdated() {
        return jdbc.update(
                "UPDATE otp_codes SET status = 'EXPIRED' " +
                        "WHERE status = 'ACTIVE' AND expires_at < NOW()");
    }
}
