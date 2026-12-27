package bank.model;

import java.math.BigDecimal;

/** Base class. Each account type supplies its own minimum balance. */
public abstract class Account {
    private final long accountNo;
    private final String holder, phone, pan;
    private final BigDecimal balance;
    private final boolean active;

    protected Account(long accountNo, String holder, String phone, String pan, BigDecimal balance, boolean active) {
        this.accountNo = accountNo; this.holder = holder; this.phone = phone;
        this.pan = pan; this.balance = balance; this.active = active;
    }

    public static Account of(AccountType type, long no, String holder, String phone, String pan,
                             BigDecimal balance, boolean active) {
        return type == AccountType.SAVINGS
                ? new SavingsAccount(no, holder, phone, pan, balance, active)
                : new CurrentAccount(no, holder, phone, pan, balance, active);
    }

    public abstract AccountType type();

    public BigDecimal withdrawable() { return balance.subtract(type().minimumBalance()).max(BigDecimal.ZERO); }

    public long accountNo() { return accountNo; }
    public String holder()  { return holder; }
    public String phone()   { return phone; }
    public String pan()     { return pan; }
    public BigDecimal balance() { return balance; }
    public boolean active() { return active; }
}
