package com.example.otp.repo;

import com.example.otp.model.OtpConfig;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OtpConfigRepo {

    private final JdbcTemplate jdbc;

    public OtpConfigRepo(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public OtpConfig get() {
        return jdbc.queryForObject(
                "SELECT code_length, expiration_seconds FROM otp_config WHERE config_key = 'X'",
                (rs, n) -> new OtpConfig(rs.getInt("code_length"), rs.getInt("expiration_seconds")));
    }

    public void update(int codeLength, int expirationSeconds) {
        jdbc.update(
                "UPDATE otp_config SET code_length = ?, expiration_seconds = ? WHERE config_key = 'X'",
                codeLength, expirationSeconds);
    }
}
