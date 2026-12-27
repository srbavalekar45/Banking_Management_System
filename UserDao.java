package bank.dao;

import java.sql.Connection;
import java.sql.SQLException;

public interface UserDao {
    String passwordHash(Connection c, String username) throws SQLException;
    boolean isEmpty(Connection c) throws SQLException;
    void insert(Connection c, String username, String hash) throws SQLException;
}
