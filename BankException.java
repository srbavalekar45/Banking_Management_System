package bank.service;

/** A rule or input error whose message can be shown to the teller. */
public class BankException extends RuntimeException {
    public BankException(String message) { super(message); }
    public BankException(String message, Throwable cause) { super(message, cause); }
}
