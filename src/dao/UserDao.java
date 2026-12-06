package dao;

import db.Database;
import model.Role;
import model.User;
import util.PasswordUtil;

import java.sql.*;
import java.util.Optional;

public final class UserDao {

    // shortcut: plain-text passwords for offline testing only, used when AppConfig.USE_DATABASE is false; remove once the database is on
    private static final java.util.Map<String, Object[]> MEMORY_USERS = java.util.Map.of(
            "admin", new Object[]{"admin123", 1, "School Administrator", Role.ADMIN},
            "adviser1", new Object[]{"adviser123", 2, "Adviser One", Role.ADVISER},
            "registrar", new Object[]{"registrar123", 3, "School Registrar", Role.REGISTRAR},
            "enrollee1", new Object[]{"enrollee123", 4, "Test Enrollee", Role.ENROLLEE});

    public Optional<User> authenticate(String username, String password) throws SQLException {
        if (!config.AppConfig.USE_DATABASE) {
            Object[] u = MEMORY_USERS.get(username);
            if (u == null || !u[0].equals(password)) return Optional.empty();
            return Optional.of(new User((Integer) u[1], username, (String) u[2], (Role) u[3]));
        }
        String sql = "SELECT id, username, full_name, role, password_hash, salt FROM users WHERE username = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                String salt = rs.getString("salt");
                String hash = rs.getString("password_hash");
                if (!PasswordUtil.verify(password, salt, hash)) return Optional.empty();
                return Optional.of(new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        Role.valueOf(rs.getString("role"))));
            }
        }
    }

    public long count() throws SQLException {
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public void create(String username, String password, String fullName, Role role) throws SQLException {
        String salt = PasswordUtil.newSalt();
        String sql = "INSERT INTO users (username, password_hash, salt, full_name, role) VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password, salt));
            ps.setString(3, salt);
            ps.setString(4, fullName);
            ps.setString(5, role.name());
            ps.executeUpdate();
        }
    }
}
