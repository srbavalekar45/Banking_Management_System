package bank.dao;

import bank.model.Account;
import bank.model.AccountType;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** The Connection is passed in so that several calls can share one database transaction. */
public interface AccountDao {
    long insert(Connection c, String holder, String phone, String pan, AccountType type, BigDecimal balance) throws SQLException;
    /** forUpdate locks the row until commit. Returns null if not found. */
    Account find(Connection c, long accountNo, boolean forUpdate) throws SQLException;
    List<Account> search(Connection c, String text) throws SQLException;
    void updateBalance(Connection c, long accountNo, BigDecimal balance) throws SQLException;
    void updatePan(Connection c, long accountNo, String pan) throws SQLException;
    void close(Connection c, long accountNo) throws SQLException;
}
