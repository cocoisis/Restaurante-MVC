package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import com.restaurante.model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

class MeserosPanel extends JPanel {

    RestauranteController c;
    DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nombre", "Apellido", "Teléfono", "Email", "Turno", "Activo"}, 0);
    JTable table = new JTable(model);
    JTextField id = Ui.txt(3), nombre = Ui.txt(10), apellido = Ui.txt(10), tel = Ui.txt(10), email = Ui.txt(14);
    JComboBox<String> turno = new JComboBox<>(new String[]{"mañana", "tarde", "noche"});
    JCheckBox activo = Ui.chk("Activo");

    MeserosPanel(RestauranteController c) {
        this.c = c;
        setLayout(new BorderLayout());
        JPanel f = new JPanel();
        id.setEditable(false);
        f.add(new JLabel("ID"));
        f.add(id);
        f.add(new JLabel("Nombre"));
        f.add(nombre);
        f.add(new JLabel("Apellido"));
        f.add(apellido);
        f.add(new JLabel("Tel"));
        f.add(tel);
        f.add(new JLabel("Email"));
        f.add(email);
        f.add(new JLabel("Turno"));
        f.add(turno);
        f.add(activo);
        JButton guardar = Ui.btn("Guardar"), nuevo = Ui.btn("Nuevo"), borrar = Ui.btn("Eliminar"), asignar = Ui.btn("Asignar mesa");
        f.add(guardar);
        f.add(nuevo);
        f.add(borrar);
        f.add(asignar);
        add(f, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        guardar.addActionListener(e -> guardar());
        nuevo.addActionListener(e -> limpiar());
        borrar.addActionListener(e -> borrar());
        asignar.addActionListener(e -> asignar());
        table.getSelectionModel().addListSelectionListener(e -> seleccionar());
        cargar();
    }

    void cargar() {
        try {
            model.setRowCount(0);
            for (Mesero m : c.meseros()) {
                model.addRow(new Object[]{m.getId(), m.getNombre(), m.getApellido(), m.getTelefono(), m.getEmail(), m.getTurno(), m.isActivo()});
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
            apellido.setText(model.getValueAt(r, 2).toString());
            tel.setText(String.valueOf(model.getValueAt(r, 3)));
            email.setText(String.valueOf(model.getValueAt(r, 4)));
            turno.setSelectedItem(model.getValueAt(r, 5));
            activo.setSelected(Boolean.parseBoolean(model.getValueAt(r, 6).toString()));
        }
    }

    void guardar() {
        try {
            int i = id.getText().isBlank() ? 0 : Integer.parseInt(id.getText());
            c.guardarMesero(new Mesero(i, nombre.getText(), apellido.getText(), tel.getText(), email.getText(), turno.getSelectedItem().toString(), activo.isSelected()));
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
                c.borrarMesero(i);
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
        apellido.setText("");
        tel.setText("");
        email.setText("");
        activo.setSelected(true);
    }

    void asignar() {
        try {
            int meseroId = Ui.id(model, table);
            if (meseroId == 0) {
                Ui.msg(this, "Selecciona un mesero");
                return;
            }
            String s = JOptionPane.showInputDialog(this, "ID de mesa a asignar:");
            if (s != null && !s.isBlank()) {
                c.asignarMesa(meseroId, Integer.parseInt(s));
                Ui.msg(this, "Mesa asignada");
            }
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }
}
