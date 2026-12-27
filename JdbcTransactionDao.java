package bank.dao;

import bank.model.Transaction;
import bank.model.TxnType;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcTransactionDao implements TransactionDao {

    @Override public void insert(Connection c, long no, TxnType type, BigDecimal amount, BigDecimal after,
                                 String teller) throws SQLException {
        String sql = "INSERT INTO transactions (account_no, type, amount, balance_after, teller) VALUES (?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, no); p.setString(2, type.name()); p.setBigDecimal(3, amount);
            p.setBigDecimal(4, after); p.setString(5, teller);
            p.executeUpdate();
        }
    }

    @Override public List<Transaction> history(Connection c, long no) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT * FROM transactions WHERE account_no = ? ORDER BY id DESC")) {
            p.setLong(1, no);
            try (ResultSet r = p.executeQuery()) {
                List<Transaction> out = new ArrayList<>();
                while (r.next())
                    out.add(new Transaction(r.getLong("id"), r.getLong("account_no"), TxnType.valueOf(r.getString("type")),
                            r.getBigDecimal("amount"), r.getBigDecimal("balance_after"), r.getString("teller"),
                            r.getTimestamp("created_at").toLocalDateTime()));
                return out;
            }
        }
    }

    @Override public BigDecimal total(Connection c, long no, TxnType type, LocalDateTime since) throws SQLException {
        return sum(c, "account_no", no, type, since);
    }

    @Override public BigDecimal tellerTotal(Connection c, String teller, TxnType type, LocalDateTime since) throws SQLException {
        return sum(c, "teller", teller, type, since);
    }

    // column is always one of the two constants above, never user input
    private BigDecimal sum(Connection c, String column, Object value, TxnType type, LocalDateTime since) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE " + column + " = ? AND type = ? AND created_at >= ?";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setObject(1, value); p.setString(2, type.name()); p.setTimestamp(3, Timestamp.valueOf(since));
            try (ResultSet r = p.executeQuery()) { r.next(); return r.getBigDecimal(1); }
        }
    }
}
