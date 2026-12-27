package bank.util;

import bank.service.BankException;
import java.math.BigDecimal;

public final class Validator {
    private static final BigDecimal MAX = new BigDecimal("1000000000");
    private Validator() { }

    public static String name(String s) {
        return match(s, "[A-Za-z][A-Za-z .']{1,59}", "Name must be 2-60 letters.");
    }
    public static String phone(String s) {
        return match(s, "[6-9][0-9]{9}", "Phone must be a 10-digit Indian mobile number.");
    }
    /** PAN is optional at opening; returns null when blank. */
    public static String pan(String s) {
        if (s == null || s.isBlank()) return null;
        return match(s.toUpperCase(), "[A-Z]{5}[0-9]{4}[A-Z]", "PAN must look like ABCDE1234F.");
    }
    public static long accountNo(String s) {
        return Long.parseLong(match(s, "[0-9]{6,18}", "Enter a valid account number."));
    }
    public static BigDecimal amount(String s) {
        String t = match(s, "[0-9]{1,10}(\\.[0-9]{1,2})?", "Amount must be a number with at most 2 decimals.");
        return amount(new BigDecimal(t));
    }
    public static BigDecimal amount(BigDecimal a) {
        if (a == null || a.signum() <= 0 || a.compareTo(MAX) > 0 || a.stripTrailingZeros().scale() > 2)
            throw new BankException("Amount must be above 0, at most 100 crore, with at most 2 decimals.");
        return a.setScale(2);
    }
    private static String match(String s, String regex, String error) {
        String t = s == null ? "" : s.trim();
        if (!t.matches(regex)) throw new BankException(error);
        return t;
    }
}
