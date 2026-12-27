package bank.service;

import bank.dao.*;
import bank.model.*;
import bank.util.Passwords;
import bank.util.Validator;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** All business rules. Every money movement is one database transaction. */
public class BankService {
    /** Simplified from news reports on the Income-tax Rules, 2026. Applied per account here. */
    public static final BigDecimal PAN_LIMIT = new BigDecimal("1000000");

    private final Db db;
    private final AccountDao accounts = new JdbcAccountDao();
    private final TransactionDao txns = new JdbcTransactionDao();
    private final UserDao users = new JdbcUserDao();
    private String teller;

    public BankService(Db db) { this.db = db; }

    public void ensureDemoTeller() {
        inTransaction(c -> {
            if (users.isEmpty(c)) users.insert(c, "teller", Passwords.hash("teller123".toCharArray()));
            return null;
        });
    }

    public boolean login(String username, char[] password) {
        String hash = inTransaction(c -> users.passwordHash(c, username));
        boolean ok = hash != null && Passwords.verify(password, hash);
        teller = ok ? username : null;
        return ok;
    }

    public String teller() { return teller; }

    public long openAccount(String holder, String phone, String pan, AccountType type, BigDecimal deposit) {
        String name = Validator.name(holder), mobile = Validator.phone(phone), panNo = Validator.pan(pan);
        BigDecimal amount = Validator.amount(deposit);
        if (amount.compareTo(type.minimumBalance()) < 0)
            throw new BankException(type + " account needs an opening deposit of at least Rs " + type.minimumBalance());
        requirePan(panNo, amount);
        return inTransaction(c -> {
            long no = accounts.insert(c, name, mobile, panNo, type, amount);
            txns.insert(c, no, TxnType.CASH_DEPOSIT, amount, amount, requireTeller());
            return no;
        });
    }

    public BigDecimal deposit(long no, BigDecimal value) {
        BigDecimal amount = Validator.amount(value);
        return inTransaction(c -> {
            Account a = lockActive(c, no);
            checkPan(c, a, TxnType.CASH_DEPOSIT, amount);
            return post(c, a, TxnType.CASH_DEPOSIT, amount, a.balance().add(amount));
        });
    }

    public BigDecimal withdraw(long no, BigDecimal value) {
        BigDecimal amount = Validator.amount(value);
        return inTransaction(c -> {
            Account a = lockActive(c, no);
            requireFunds(a, amount);
            checkPan(c, a, TxnType.CASH_WITHDRAWAL, amount);
            return post(c, a, TxnType.CASH_WITHDRAWAL, amount, a.balance().subtract(amount));
        });
    }

    public void transfer(long from, long to, BigDecimal value) {
        BigDecimal amount = Validator.amount(value);
        if (from == to) throw new BankException("Choose two different accounts.");
        inTransaction(c -> {
            // Always lock the lower number first, so two opposite transfers cannot deadlock.
            Account first = lockActive(c, Math.min(from, to));
            Account second = lockActive(c, Math.max(from, to));
            Account src = first.accountNo() == from ? first : second;
            Account dst = src == first ? second : first;
            requireFunds(src, amount);
            post(c, src, TxnType.TRANSFER_OUT, amount, src.balance().subtract(amount));
            post(c, dst, TxnType.TRANSFER_IN, amount, dst.balance().add(amount));
            return null;
        });
    }

    /** Pays out the whole balance in cash and marks the account closed. History is kept. */
    public BigDecimal closeAccount(long no) {
        return inTransaction(c -> {
            Account a = lockActive(c, no);
            BigDecimal payout = a.balance();
            if (payout.signum() > 0) {
                checkPan(c, a, TxnType.CASH_WITHDRAWAL, payout);
                post(c, a, TxnType.CASH_WITHDRAWAL, payout, BigDecimal.ZERO);
            }
            accounts.close(c, no);
            return payout;
        });
    }

    public void updatePan(long no, String pan) {
        String panNo = Validator.pan(pan);
        if (panNo == null) throw new BankException("Enter the PAN.");
        inTransaction(c -> {
            lockActive(c, no);
            accounts.updatePan(c, no, panNo);
            return null;
        });
    }

    public Account account(long no) {
        return inTransaction(c -> require(accounts.find(c, no, false), no));
    }

    public List<Account> search(String text) {
        return inTransaction(c -> accounts.search(c, text == null ? "" : text.trim()));
    }

    public List<Transaction> history(long no) {
        return inTransaction(c -> {
            require(accounts.find(c, no, false), no);
            return txns.history(c, no);
        });
    }

    /** Cash received and paid out by the logged-in teller today. */
    public BigDecimal[] daySummary() {
        LocalDateTime today = LocalDate.now().atStartOfDay();
        return inTransaction(c -> new BigDecimal[] {
                txns.tellerTotal(c, requireTeller(), TxnType.CASH_DEPOSIT, today),
                txns.tellerTotal(c, requireTeller(), TxnType.CASH_WITHDRAWAL, today)});
    }

    private BigDecimal post(Connection c, Account a, TxnType type, BigDecimal amount, BigDecimal after) throws SQLException {
        accounts.updateBalance(c, a.accountNo(), after);
        txns.insert(c, a.accountNo(), type, amount, after, requireTeller());
        return after;
    }

    private void checkPan(Connection c, Account a, TxnType type, BigDecimal amount) throws SQLException {
        LocalDate now = LocalDate.now();
        LocalDate yearStart = LocalDate.of(now.getMonthValue() >= 4 ? now.getYear() : now.getYear() - 1, 4, 1);
        requirePan(a.pan(), txns.total(c, a.accountNo(), type, yearStart.atStartOfDay()).add(amount));
    }

    private void requirePan(String pan, BigDecimal yearTotal) {
        if (pan == null && yearTotal.compareTo(PAN_LIMIT) >= 0)
            throw new BankException("PAN required: cash in this financial year would reach Rs 10,00,000.");
    }

    private void requireFunds(Account a, BigDecimal amount) {
        if (amount.compareTo(a.withdrawable()) > 0)
            throw new BankException("Insufficient funds. Available above minimum balance: Rs " + a.withdrawable().toPlainString());
    }

    private Account lockActive(Connection c, long no) throws SQLException {
        Account a = require(accounts.find(c, no, true), no);
        if (!a.active()) throw new BankException("Account " + no + " is closed.");
        return a;
    }

    private Account require(Account a, long no) {
        if (a == null) throw new BankException("No account " + no + ".");
        return a;
    }

    private String requireTeller() {
        if (teller == null) throw new BankException("Please log in first.");
        return teller;
    }

    private interface Work<T> { T run(Connection c) throws SQLException; }

    /** Commits if the work succeeds, rolls everything back if anything fails. */
    private <T> T inTransaction(Work<T> work) {
        try (Connection c = db.open()) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new BankException("Database error: " + e.getMessage(), e);
        }
    }
}
