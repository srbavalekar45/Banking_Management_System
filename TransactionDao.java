package bank.dao;

import bank.model.Transaction;
import bank.model.TxnType;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionDao {
    void insert(Connection c, long accountNo, TxnType type, BigDecimal amount, BigDecimal balanceAfter, String teller) throws SQLException;
    List<Transaction> history(Connection c, long accountNo) throws SQLException;
    /** Total of one transaction type for one account since a moment. */
    BigDecimal total(Connection c, long accountNo, TxnType type, LocalDateTime since) throws SQLException;
    /** Total of one transaction type handled by one teller since a moment. */
    BigDecimal tellerTotal(Connection c, String teller, TxnType type, LocalDateTime since) throws SQLException;
}
