package com.restaurante.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

/**
 * @author loone
 */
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

    // --- NUEVO: Utilidad para la concurrencia visual ---
    static JProgressBar loader() {
        JProgressBar pb = new JProgressBar();
        pb.setIndeterminate(true);
        pb.setVisible(false);
        
        // Estilo minimalista
        UIManager.put("ProgressBar.foreground", Color.decode("#2D8B97"));
        UIManager.put("ProgressBar.background", Color.WHITE);
        UIManager.put("ProgressBar.border", BorderFactory.createEmptyBorder());
        
        return pb;
    }
}