package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import com.restaurante.model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

class PedidosPanel extends JPanel {

    RestauranteController c;
    JComboBox<Mesa> mesas = new JComboBox<>();
    JComboBox<Mesero> meseros = new JComboBox<>();
    JComboBox<Cliente> clientes = new JComboBox<>();
    JComboBox<Producto> productos = new JComboBox<>();
    JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    DefaultTableModel detModel = new DefaultTableModel(new String[]{"Producto ID", "Producto", "Cantidad", "Precio", "Subtotal"}, 0);
    JTable detTable = new JTable(detModel);
    DefaultTableModel pedModel = new DefaultTableModel(new String[]{"ID", "Fecha", "Estado", "Total", "Mesa", "Mesero", "Cliente"}, 0);
    JTable pedTable = new JTable(pedModel);
    DefaultTableModel verDetModel = new DefaultTableModel(new String[]{"Producto", "Cantidad", "Precio", "Subtotal"}, 0);
    JTable verDetTable = new JTable(verDetModel);

    PedidosPanel(RestauranteController c) {
        this.c = c;
        setLayout(new BorderLayout());
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, crearPedidoPanel(), listarPanel());
        split.setResizeWeight(.45);
        add(split, BorderLayout.CENTER);
        refrescarCombos();
        cargarPedidos();
    }

    JPanel crearPedidoPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel form = new JPanel();
        form.add(new JLabel("Mesa"));
        form.add(mesas);
        form.add(new JLabel("Mesero"));
        form.add(meseros);
        form.add(new JLabel("Cliente"));
        form.add(clientes);
        form.add(new JLabel("Producto"));
        form.add(productos);
        form.add(new JLabel("Cant."));
        form.add(cantidad);
        JButton add = Ui.btn("Agregar producto"), quitar = Ui.btn("Quitar"), crear = Ui.btn("Crear pedido"), ref = Ui.btn("Refrescar");
        form.add(add);
        form.add(quitar);
        form.add(crear);
        form.add(ref);
        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(detTable), BorderLayout.CENTER);
        add.addActionListener(e -> agregarDetalle());
        quitar.addActionListener(e -> {
            int r = detTable.getSelectedRow();
            if (r >= 0) {
                detModel.removeRow(r);
            }
        });
        crear.addActionListener(e -> crearPedido());
        ref.addActionListener(e -> {
            refrescarCombos();
            cargarPedidos();
        });
        return p;
    }

    
    JPanel listarPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel();
        JButton detalle = Ui.btn("Ver detalle"), estado = Ui.btn("Cambiar estado"), reload = Ui.btn("Recargar");
        top.add(detalle);
        top.add(estado);
        top.add(reload);
        p.add(top, BorderLayout.NORTH);
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(pedTable), new JScrollPane(verDetTable));
        sp.setResizeWeight(.65);
        p.add(sp, BorderLayout.CENTER);
        detalle.addActionListener(e -> verDetalle());
        estado.addActionListener(e -> cambiarEstado());
        reload.addActionListener(e -> cargarPedidos());
        return p;
    }
    

    void refrescarCombos() {
        try {
            mesas.removeAllItems();
            for (Mesa m : c.mesas()) {
                mesas.addItem(m);
            }
            meseros.removeAllItems();
            for (Mesero m : c.meseros()) {
                meseros.addItem(m);
            }
            clientes.removeAllItems();
            clientes.addItem(new Cliente(0, "Sin cliente", null, null));
            for (Cliente cl : c.clientes()) {
                clientes.addItem(cl);
            }
            productos.removeAllItems();
            for (Producto pr : c.productos()) {
                if (pr.isDisponible()) {
                    productos.addItem(pr);
                }
            }
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void agregarDetalle() {
        Producto pr = (Producto) productos.getSelectedItem();
        if (pr == null) {
            return;
        }
        int cant = (int) cantidad.getValue();
        detModel.addRow(new Object[]{pr.getId(), pr.getNombre(), cant, pr.getPrecio(), pr.getPrecio().multiply(java.math.BigDecimal.valueOf(cant))});
    }

    void crearPedido() {
        try {
            Mesa mesa = (Mesa) mesas.getSelectedItem();
            Mesero mesero = (Mesero) meseros.getSelectedItem();
            Cliente cliente = (Cliente) clientes.getSelectedItem();
            if (mesa == null || mesero == null || detModel.getRowCount() == 0) {
                Ui.msg(this, "Selecciona mesa, mesero y agrega productos");
                return;
            }
            java.util.List<DetallePedido> detalles = new ArrayList<>();
            for (int i = 0; i < detModel.getRowCount(); i++) {
                detalles.add(new DetallePedido(Integer.parseInt(detModel.getValueAt(i, 0).toString()), Integer.parseInt(detModel.getValueAt(i, 2).toString()), new java.math.BigDecimal(detModel.getValueAt(i, 3).toString())));
            }
            Integer clienteId = (cliente == null || cliente.getId() == 0) ? null : cliente.getId();
            int id = c.crearPedido(mesa.getId(), mesero.getId(), clienteId, detalles);
            Ui.msg(this, "Pedido creado con ID: " + id);
            detModel.setRowCount(0);
            refrescarCombos();
            cargarPedidos();
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    
     void cargarPedidos() {
        try {
            pedModel.setRowCount(0);
            for (Object[] r : c.pedidos()) {
                pedModel.addRow(r);
            }
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }
 
    void verDetalle() {
        try {
            int id = Ui.id(pedModel, pedTable);
            if (id == 0) {
                return;
            }
            verDetModel.setRowCount(0);
            for (Object[] r : c.detallePedido(id)) {
                verDetModel.addRow(r);
            }
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void cambiarEstado() {
        try {
            int id = Ui.id(pedModel, pedTable);
            if (id == 0) {
                return;
            }
            String s = (String) JOptionPane.showInputDialog(this, "Nuevo estado", "Estado", JOptionPane.QUESTION_MESSAGE, null, new String[]{"pendiente", "preparando", "servido", "cancelado", "pagado"}, "preparando");
            if (s != null) {
                c.cambiarEstado(id, s);
                cargarPedidos();
            }
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

}
