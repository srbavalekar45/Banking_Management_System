import bank.dao.Db;
import bank.model.AccountType;
import bank.service.BankException;
import bank.service.BankService;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/** Runs against the database in db.properties. It adds test accounts, so use a test database. */
public class BankServiceTest {
    static int passed, failed;

    public static void main(String[] args) throws Exception {
        Db db = Db.fromFile(Path.of(args.length > 0 ? args[0] : "db.properties"));
        db.initSchema(Path.of("sql", "schema.sql"));
        BankService bank = new BankService(db);
        bank.ensureDemoTeller();

        check("wrong password rejected", !bank.login("teller", "nope".toCharArray()));
        check("correct password accepted", bank.login("teller", "teller123".toCharArray()));

        long a = bank.openAccount("Test One", "9876543210", "", AccountType.SAVINGS, rs("5000"));
        long b = bank.openAccount("Test Two", "9876543211", "", AccountType.CURRENT, rs("10000"));
        rejects("bad phone", () -> bank.openAccount("Test", "123", "", AccountType.SAVINGS, rs("5000")));
        rejects("opening below minimum", () -> bank.openAccount("Test", "9876543210", "", AccountType.CURRENT, rs("100")));
        rejects("negative deposit", () -> bank.deposit(a, rs("-5")));
        rejects("three decimals", () -> bank.deposit(a, rs("1.005")));

        check("deposit adds", same(bank.deposit(a, rs("500")), "5500"));
        check("withdraw subtracts", same(bank.withdraw(a, rs("1500")), "4000"));
        rejects("minimum balance protected", () -> bank.withdraw(a, rs("3000.01")));

        bank.transfer(a, b, rs("1000"));
        check("transfer debits", same(bank.account(a).balance(), "3000"));
        check("transfer credits", same(bank.account(b).balance(), "11000"));
        rejects("transfer to missing account", () -> bank.transfer(a, 999999999L, rs("100")));
        check("failed transfer changes nothing", same(bank.account(a).balance(), "3000"));

        rejects("PAN needed at Rs 10 lakh", () -> bank.deposit(a, rs("1000000")));
        bank.updatePan(a, "ABCDE1234F");
        check("allowed once PAN is added", same(bank.deposit(a, rs("1000000")), "1003000"));

        // 20 tellers try to withdraw 1000 at once from an account with 6000 available
        ExecutorService pool = Executors.newFixedThreadPool(10);
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < 20; i++)
            results.add(pool.submit(() -> {
                try { bank.withdraw(b, rs("1000")); return true; }
                catch (BankException e) { return false; }
            }));
        int ok = 0;
        for (Future<Boolean> f : results) if (f.get()) ok++;
        pool.shutdown();
        check("concurrent withdrawals: exactly 6 succeed", ok == 6);
        check("concurrent withdrawals: balance is 5000", same(bank.account(b).balance(), "5000"));

        check("close pays out balance", same(bank.closeAccount(b), "5000"));
        rejects("closed account refuses deposits", () -> bank.deposit(b, rs("100")));
        check("history kept after closing", !bank.history(b).isEmpty());

        System.out.println(passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    static BigDecimal rs(String s) { return new BigDecimal(s); }
    static boolean same(BigDecimal x, String y) { return x.compareTo(rs(y)) == 0; }
    static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }
    static void rejects(String name, Runnable r) {
        try { r.run(); check(name, false); }
        catch (BankException e) { check(name, true); }
    }
}
