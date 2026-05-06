package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import com.restaurante.model.Cliente;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

class ClientesPanel extends JPanel {

    RestauranteController c;
    DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nombre", "Teléfono", "Email"}, 0);
    JTable table = new JTable(model);
    JTextField id = Ui.txt(3), nombre = Ui.txt(18), tel = Ui.txt(10), email = Ui.txt(16);

    ClientesPanel(RestauranteController c) {
        this.c = c;
        setLayout(new BorderLayout());
        JPanel f = new JPanel();
        id.setEditable(false);
        f.add(new JLabel("ID"));
        f.add(id);
        f.add(new JLabel("Nombre"));
        f.add(nombre);
        f.add(new JLabel("Tel"));
        f.add(tel);
        f.add(new JLabel("Email"));
        f.add(email);
        JButton g = Ui.btn("Guardar"), n = Ui.btn("Nuevo"), b = Ui.btn("Eliminar");
        f.add(g);
        f.add(n);
        f.add(b);
        add(f, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        g.addActionListener(e -> guardar());
        n.addActionListener(e -> limpiar());
        b.addActionListener(e -> borrar());
        table.getSelectionModel().addListSelectionListener(e -> seleccionar());
        cargar();
    }

    void cargar() {
        try {
            model.setRowCount(0);
            for (Cliente x : c.clientes()) {
                model.addRow(new Object[]{x.getId(), x.getNombre(), x.getTelefono(), x.getEmail()});
            }
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void seleccionar() {
        int r = table.getSelectedRow();
        if (r >= 0) {
            id.setText(model.getValueAt(r, 0).toString());
            nombre.setText(model.getValueAt(r, 1).toString());
            tel.setText(String.valueOf(model.getValueAt(r, 2)));
            email.setText(String.valueOf(model.getValueAt(r, 3)));
        }
    }

    void guardar() {
        try {
            int i = id.getText().isBlank() ? 0 : Integer.parseInt(id.getText());
            c.guardarCliente(new Cliente(i, nombre.getText(), tel.getText(), email.getText()));
            limpiar();
            cargar();
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void borrar() {
        try {
            int i = Ui.id(model, table);
            if (i > 0) {
                c.borrarCliente(i);
            }
            cargar();
            limpiar();
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void limpiar() {
        id.setText("");
        nombre.setText("");
        tel.setText("");
        email.setText("");
    }
}
