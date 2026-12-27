package bank.dao;

import java.sql.*;

public class JdbcUserDao implements UserDao {
    @Override public String passwordHash(Connection c, String username) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT password_hash FROM users WHERE username = ?")) {
            p.setString(1, username);
            try (ResultSet r = p.executeQuery()) { return r.next() ? r.getString(1) : null; }
        }
    }
    @Override public boolean isEmpty(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT COUNT(*) FROM users")) {
            r.next(); return r.getLong(1) == 0;
        }
    }
    @Override public void insert(Connection c, String username, String hash) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("INSERT INTO users VALUES (?,?)")) {
            p.setString(1, username); p.setString(2, hash); p.executeUpdate();
        }
    }
}
