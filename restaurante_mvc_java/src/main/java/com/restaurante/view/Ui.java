package com.restaurante.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class Ui {

    static JTextField txt(int cols) {
        return new JTextField(cols);
    }

    static JCheckBox chk(String s) {
        return new JCheckBox(s, true);
    }

    static JButton btn(String s) {
        return new JButton(s);
    }

    static void msg(Component c, String m) {
        JOptionPane.showMessageDialog(c, m);
    }

    static void err(Component c, Exception e) {
        JOptionPane.showMessageDialog(c, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    static int id(DefaultTableModel m, JTable t) {
        int r = t.getSelectedRow();
        if (r < 0) {
            return 0;
        }
        return Integer.parseInt(m.getValueAt(r, 0).toString());
    }

    static BigDecimal money(String s) {
        return new BigDecimal(s.trim());
    }
}
