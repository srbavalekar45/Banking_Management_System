package bank;

import bank.dao.Db;
import bank.service.BankService;
import bank.ui.LoginDialog;
import bank.ui.MainFrame;
import java.nio.file.Path;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                Db db = Db.fromFile(Path.of("db.properties"));
                db.initSchema(Path.of("sql", "schema.sql"));
                BankService bank = new BankService(db);
                bank.ensureDemoTeller();
                if (new LoginDialog(bank).showAndWait()) new MainFrame(bank).setVisible(true);
                else System.exit(0);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Could not start: " + e.getMessage());
                System.exit(1);
            }
        });
    }
}
