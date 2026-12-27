package bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(long id, long accountNo, TxnType type, BigDecimal amount,
                          BigDecimal balanceAfter, String teller, LocalDateTime at) { }
