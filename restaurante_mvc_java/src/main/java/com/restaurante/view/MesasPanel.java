package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import com.restaurante.model.Mesa;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

class MesasPanel extends JPanel {

    RestauranteController c;
    DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Número", "Capacidad", "Estado", "Ubicación"}, 0);
    JTable table = new JTable(model);
    JTextField id = Ui.txt(3), num = Ui.txt(5), cap = Ui.txt(5), ubi = Ui.txt(10);
    JComboBox<String> estado = new JComboBox<>(new String[]{"libre", "ocupada", "reservada"});

    MesasPanel(RestauranteController c) {
        this.c = c;
        setLayout(new BorderLayout());
        JPanel f = new JPanel();
        id.setEditable(false);
        f.add(new JLabel("ID"));
        f.add(id);
        f.add(new JLabel("Número"));
        f.add(num);
        f.add(new JLabel("Capacidad"));
        f.add(cap);
        f.add(new JLabel("Estado"));
        f.add(estado);
        f.add(new JLabel("Ubicación"));
        f.add(ubi);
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
            for (Mesa m : c.mesas()) {
                model.addRow(new Object[]{m.getId(), m.getNumero(), m.getCapacidad(), m.getEstado(), m.getUbicacion()});
            }
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void seleccionar() {
        int r = table.getSelectedRow();
        if (r >= 0) {
            id.setText(model.getValueAt(r, 0).toString());
            num.setText(model.getValueAt(r, 1).toString());
            cap.setText(model.getValueAt(r, 2).toString());
            estado.setSelectedItem(model.getValueAt(r, 3));
            ubi.setText(String.valueOf(model.getValueAt(r, 4)));
        }
    }

    void guardar() {
        try {
            int i = id.getText().isBlank() ? 0 : Integer.parseInt(id.getText());
            c.guardarMesa(new Mesa(i, Integer.parseInt(num.getText()), Integer.parseInt(cap.getText()), estado.getSelectedItem().toString(), ubi.getText()));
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
                c.borrarMesa(i);
            }
            cargar();
            limpiar();
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void limpiar() {
        id.setText("");
        num.setText("");
        cap.setText("4");
        ubi.setText("");
        estado.setSelectedItem("libre");
    }
}
