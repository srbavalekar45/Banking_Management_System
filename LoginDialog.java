package bank.ui;

import bank.service.BankService;
import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    private boolean ok;

    public LoginDialog(BankService bank) {
        super((Frame) null, "Teller login", true);
        JTextField user = new JTextField(16);
        JPasswordField pass = new JPasswordField(16);
        JButton login = new JButton("Log in");
        login.addActionListener(e -> {
            try {
                if (bank.login(user.getText().trim(), pass.getPassword())) { ok = true; dispose(); }
                else JOptionPane.showMessageDialog(this, "Wrong username or password.");
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        add(Forms.form(new String[] {"Username", "Password"}, new JComponent[] {user, pass}, login));
        getRootPane().setDefaultButton(login);
        pack();
        setLocationRelativeTo(null);
    }

    public boolean showAndWait() { setVisible(true); return ok; }
}
