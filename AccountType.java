package bank.model;

import java.math.BigDecimal;

public enum AccountType {
    SAVINGS("1000"), CURRENT("5000");

    private final BigDecimal minimumBalance;
    AccountType(String min) { minimumBalance = new BigDecimal(min); }
    public BigDecimal minimumBalance() { return minimumBalance; }
}
