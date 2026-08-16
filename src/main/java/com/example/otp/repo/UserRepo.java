package com.example.otp.repo;

import com.example.otp.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserRepo {

    private final JdbcTemplate jdbc;

    private static final RowMapper<User> MAPPER = (rs, n) -> new User(
            rs.getInt("id"),
            rs.getString("login"),
            rs.getString("password_hash"),
            rs.getString("role"));

    public UserRepo(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean existsByLogin(String login) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE login = ?", Integer.class, login);
        return count != null && count > 0;
    }

    public void save(String login, String passwordHash, String role) {
        jdbc.update("INSERT INTO users (login, password_hash, role) VALUES (?, ?, ?)",
                login, passwordHash, role);
    }

    public Optional<User> findByLogin(String login) {
        List<User> list = jdbc.query(
                "SELECT id, login, password_hash, role FROM users WHERE login = ?", MAPPER, login);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<User> findAllNonAdmins() {
        return jdbc.query(
                "SELECT id, login, password_hash, role FROM users WHERE role <> 'ADMIN' ORDER BY id",
                MAPPER);
    }

    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM users WHERE id = ?", id);
    }

    public boolean adminExists() {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'", Integer.class);
        return count != null && count > 0;
    }
}
