package bank.dao;

import bank.model.Account;
import bank.model.AccountType;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcAccountDao implements AccountDao {

    @Override public long insert(Connection c, String holder, String phone, String pan, AccountType type,
                                 BigDecimal balance) throws SQLException {
        String sql = "INSERT INTO accounts (holder, phone, pan, type, balance) VALUES (?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, holder); p.setString(2, phone); p.setString(3, pan);
            p.setString(4, type.name()); p.setBigDecimal(5, balance);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { r.next(); return r.getLong(1); }
        }
    }

    @Override public Account find(Connection c, long no, boolean forUpdate) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_no = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, no);
            try (ResultSet r = p.executeQuery()) { return r.next() ? map(r) : null; }
        }
    }

    @Override public List<Account> search(Connection c, String text) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE holder LIKE ? OR phone LIKE ? ORDER BY account_no";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, "%" + text + "%"); p.setString(2, "%" + text + "%");
            try (ResultSet r = p.executeQuery()) {
                List<Account> out = new ArrayList<>();
                while (r.next()) out.add(map(r));
                return out;
            }
        }
    }

    @Override public void updateBalance(Connection c, long no, BigDecimal balance) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("UPDATE accounts SET balance = ? WHERE account_no = ?")) {
            p.setBigDecimal(1, balance); p.setLong(2, no); p.executeUpdate();
        }
    }

    @Override public void updatePan(Connection c, long no, String pan) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("UPDATE accounts SET pan = ? WHERE account_no = ?")) {
            p.setString(1, pan); p.setLong(2, no); p.executeUpdate();
        }
    }

    @Override public void close(Connection c, long no) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("UPDATE accounts SET active = FALSE WHERE account_no = ?")) {
            p.setLong(1, no); p.executeUpdate();
        }
    }

    private Account map(ResultSet r) throws SQLException {
        return Account.of(AccountType.valueOf(r.getString("type")), r.getLong("account_no"), r.getString("holder"),
                r.getString("phone"), r.getString("pan"), r.getBigDecimal("balance"), r.getBoolean("active"));
    }
}
