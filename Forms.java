package bank.ui;

import javax.swing.*;
import java.awt.*;

final class Forms {
    private Forms() { }

    static JPanel form(String[] labels, JComponent[] fields, JButton... buttons) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labels.length; i++) {
            g.gridy = i; g.gridx = 0;
            p.add(new JLabel(labels[i]), g);
            g.gridx = 1;
            p.add(fields[i], g);
        }
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (JButton b : buttons) { row.add(b); row.add(Box.createHorizontalStrut(8)); }
        g.gridy = labels.length; g.gridx = 1;
        p.add(row, g);
        return p;
    }

    static JPanel top(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(c, BorderLayout.NORTH);
        return p;
    }
}
