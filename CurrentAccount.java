package bank.model;

import java.math.BigDecimal;

public class CurrentAccount extends Account {
    CurrentAccount(long no, String holder, String phone, String pan, BigDecimal balance, boolean active) {
        super(no, holder, phone, pan, balance, active);
    }
    @Override public AccountType type() { return AccountType.CURRENT; }
}
