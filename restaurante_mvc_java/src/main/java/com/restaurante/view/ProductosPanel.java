package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import com.restaurante.model.Producto;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;

class ProductosPanel extends JPanel {

    RestauranteController c;
    DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción", "Precio", "Categoría", "Disponible"}, 0);
    JTable table = new JTable(model);
    JTextField id = Ui.txt(3), nombre = Ui.txt(12), desc = Ui.txt(20), precio = Ui.txt(7), cat = Ui.txt(10);
    JCheckBox disp = Ui.chk("Disponible");

    ProductosPanel(RestauranteController c) {
        this.c = c;
        setLayout(new BorderLayout());
        JPanel f = new JPanel();
        id.setEditable(false);
        f.add(new JLabel("ID"));
        f.add(id);
        f.add(new JLabel("Nombre"));
        f.add(nombre);
        f.add(new JLabel("Desc"));
        f.add(desc);
        f.add(new JLabel("Precio"));
        f.add(precio);
        f.add(new JLabel("Categoría"));
        f.add(cat);
        f.add(disp);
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
            for (Producto p : c.productos()) {
                model.addRow(new Object[]{p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getCategoria(), p.isDisponible()});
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
            desc.setText(String.valueOf(model.getValueAt(r, 2)));
            precio.setText(model.getValueAt(r, 3).toString());
            cat.setText(String.valueOf(model.getValueAt(r, 4)));
            disp.setSelected(Boolean.parseBoolean(model.getValueAt(r, 5).toString()));
        }
    }

    void guardar() {
        try {
            int i = id.getText().isBlank() ? 0 : Integer.parseInt(id.getText());
            c.guardarProducto(new Producto(i, nombre.getText(), desc.getText(), new BigDecimal(precio.getText()), cat.getText(), disp.isSelected()));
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
                c.borrarProducto(i);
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
        desc.setText("");
        precio.setText("0.00");
        cat.setText("");
        disp.setSelected(true);
    }
}
