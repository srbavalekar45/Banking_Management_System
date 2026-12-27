package bank.ui;

import bank.model.*;
import bank.service.BankException;
import bank.service.BankService;
import bank.util.Validator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {
    private final BankService bank;

    public MainFrame(BankService bank) {
        super("Banking Management System - " + bank.teller());
        this.bank = bank;
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Open account", openTab());
        tabs.addTab("Cash", cashTab());
        tabs.addTab("Transfer", transferTab());
        tabs.addTab("Accounts", accountsTab());
        tabs.addTab("History", historyTab());
        tabs.addTab("Day summary", summaryTab());
        add(tabs);
        setSize(820, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private JPanel openTab() {
        JTextField name = new JTextField(22), phone = new JTextField(22), pan = new JTextField(22), dep = new JTextField(22);
        JComboBox<AccountType> type = new JComboBox<>(AccountType.values());
        JButton open = button("Open account", () -> {
            long no = bank.openAccount(name.getText(), phone.getText(), pan.getText(),
                    (AccountType) type.getSelectedItem(), Validator.amount(dep.getText()));
            info("Account opened. Number: " + no);
            for (JTextField f : new JTextField[] {name, phone, pan, dep}) f.setText("");
        });
        return Forms.top(Forms.form(new String[] {"Holder name", "Mobile", "PAN (optional)", "Account type", "Opening cash (Rs)"},
                new JComponent[] {name, phone, pan, type, dep}, open));
    }

    private JPanel cashTab() {
        JTextField no = new JTextField(22), amt = new JTextField(22);
        JButton in = button("Deposit", () -> {
            long a = Validator.accountNo(no.getText());
            BigDecimal v = Validator.amount(amt.getText());
            if (confirm("Deposit Rs " + v + " to " + describe(a) + "?")) {
                info("Done. New balance: Rs " + bank.deposit(a, v));
                amt.setText("");
            }
        });
        JButton out = button("Withdraw", () -> {
            long a = Validator.accountNo(no.getText());
            BigDecimal v = Validator.amount(amt.getText());
            if (confirm("Pay Rs " + v + " from " + describe(a) + "?")) {
                info("Done. New balance: Rs " + bank.withdraw(a, v));
                amt.setText("");
            }
        });
        return Forms.top(Forms.form(new String[] {"Account number", "Amount (Rs)"}, new JComponent[] {no, amt}, in, out));
    }

    private JPanel transferTab() {
        JTextField from = new JTextField(22), to = new JTextField(22), amt = new JTextField(22);
        JButton go = button("Transfer", () -> {
            long f = Validator.accountNo(from.getText()), t = Validator.accountNo(to.getText());
            BigDecimal v = Validator.amount(amt.getText());
            if (confirm("Transfer Rs " + v + " from " + describe(f) + " to " + describe(t) + "?")) {
                bank.transfer(f, t, v);
                info("Transfer complete.");
                amt.setText("");
            }
        });
        return Forms.top(Forms.form(new String[] {"From account", "To account", "Amount (Rs)"},
                new JComponent[] {from, to, amt}, go));
    }

    private JPanel accountsTab() {
        DefaultTableModel model = table("Account", "Holder", "Mobile", "PAN", "Type", "Balance (Rs)", "Status");
        JTable view = new JTable(model);
        JTextField q = new JTextField(20);
        Runnable load = () -> {
            model.setRowCount(0);
            for (Account a : bank.search(q.getText()))
                model.addRow(new Object[] {a.accountNo(), a.holder(), a.phone(), a.pan() == null ? "-" : a.pan(),
                        a.type(), a.balance(), a.active() ? "Active" : "Closed"});
        };
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("Name or mobile"));
        bar.add(q);
        bar.add(button("Search / refresh", load));
        bar.add(button("Update PAN", () -> {
            long no = selected(view);
            String pan = JOptionPane.showInputDialog(this, "PAN for account " + no);
            if (pan != null) { bank.updatePan(no, pan); load.run(); }
        }));
        bar.add(button("Close account", () -> {
            long no = selected(view);
            if (confirm("Close " + describe(no) + " and pay out the full balance in cash?")) {
                info("Closed. Cash paid out: Rs " + bank.closeAccount(no));
                load.run();
            }
        }));
        JPanel p = new JPanel(new BorderLayout());
        p.add(bar, BorderLayout.NORTH);
        p.add(new JScrollPane(view));
        return p;
    }

    private JPanel historyTab() {
        DefaultTableModel model = table("Txn", "Date and time", "Type", "Amount (Rs)", "Balance (Rs)", "Teller");
        JTextField no = new JTextField(14);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("Account number"));
        bar.add(no);
        bar.add(button("Show history", () -> {
            model.setRowCount(0);
            for (Transaction t : bank.history(Validator.accountNo(no.getText())))
                model.addRow(new Object[] {t.id(), t.at().format(f), t.type(), t.amount(), t.balanceAfter(), t.teller()});
        }));
        JPanel p = new JPanel(new BorderLayout());
        p.add(bar, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(model)));
        return p;
    }

    private JPanel summaryTab() {
        JLabel in = new JLabel("-"), out = new JLabel("-"), net = new JLabel("-");
        JButton refresh = button("Refresh", () -> {
            BigDecimal[] s = bank.daySummary();
            in.setText("Rs " + s[0]);
            out.setText("Rs " + s[1]);
            net.setText("Rs " + s[0].subtract(s[1]));
        });
        return Forms.top(Forms.form(new String[] {"Cash received today", "Cash paid out today", "Net change in drawer"},
                new JComponent[] {in, out, net}, refresh));
    }

    /** One place for error handling, so every button reports problems the same way. */
    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (BankException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot complete", JOptionPane.WARNING_MESSAGE);
            }
        });
        return b;
    }

    private String describe(long no) {
        Account a = bank.account(no);
        return a.accountNo() + " (" + a.holder() + ")";
    }

    private long selected(JTable t) {
        if (t.getSelectedRow() < 0) throw new BankException("Select an account in the table first.");
        return (Long) t.getValueAt(t.getSelectedRow(), 0);
    }

    private static DefaultTableModel table(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void info(String message) { JOptionPane.showMessageDialog(this, message); }
}
