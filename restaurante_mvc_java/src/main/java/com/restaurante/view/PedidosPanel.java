package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import com.restaurante.model.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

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
    
    // 1. Instanciamos el loader
    JProgressBar loader = Ui.loader();

    PedidosPanel(RestauranteController c) {
        this.c = c;
        setLayout(new BorderLayout());
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, crearPedidoPanel(), listarPanel());
        split.setResizeWeight(.45);
        add(split, BorderLayout.CENTER);
        
        // Agregamos el loader en la parte inferior de la vista principal
        add(loader, BorderLayout.SOUTH);
        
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

    // Estructura interna para almacenar los resultados paralelos
    private static class ComboData {
        List<Mesa> m; List<Mesero> me; List<Cliente> cl; List<Producto> pr;
    }

    void refrescarCombos() {
        loader.setVisible(true);
        SwingWorker<ComboData, Void> worker = new SwingWorker<>() {
            @Override
            protected ComboData doInBackground() throws Exception {
                ComboData data = new ComboData();
                
                // Lanzamos las 4 consultas a la BD en paralelo
                CompletableFuture<Void> fMesas = CompletableFuture.runAsync(() -> {
                    try { data.m = c.mesas(); } catch (Exception e) { throw new RuntimeException(e); }
                });
                CompletableFuture<Void> fMeseros = CompletableFuture.runAsync(() -> {
                    try { data.me = c.meseros(); } catch (Exception e) { throw new RuntimeException(e); }
                });
                CompletableFuture<Void> fClientes = CompletableFuture.runAsync(() -> {
                    try { data.cl = c.clientes(); } catch (Exception e) { throw new RuntimeException(e); }
                });
                CompletableFuture<Void> fProductos = CompletableFuture.runAsync(() -> {
                    try { data.pr = c.productos(); } catch (Exception e) { throw new RuntimeException(e); }
                });

                // Esperamos a que los 4 hilos terminen
                CompletableFuture.allOf(fMesas, fMeseros, fClientes, fProductos).join();
                return data;
            }

            @Override
            protected void done() {
                try {
                    ComboData d = get();
                    
                    mesas.removeAllItems();
                    for (Mesa m : d.m) mesas.addItem(m);
                    
                    meseros.removeAllItems();
                    for (Mesero m : d.me) meseros.addItem(m);
                    
                    clientes.removeAllItems();
                    clientes.addItem(new Cliente(0, "Sin cliente", null, null));
                    for (Cliente cl : d.cl) clientes.addItem(cl);
                    
                    productos.removeAllItems();
                    for (Producto pr : d.pr) {
                        if (pr.isDisponible()) productos.addItem(pr);
                    }
                } catch (Exception e) {
                    Ui.err(PedidosPanel.this, new Exception("Error al cargar combos: " + e.getMessage()));
                } finally {
                    loader.setVisible(false);
                }
            }
        };
        worker.execute();
    }

    void agregarDetalle() {
        Producto pr = (Producto) productos.getSelectedItem();
        if (pr == null) return;
        int cant = (int) cantidad.getValue();
        detModel.addRow(new Object[]{pr.getId(), pr.getNombre(), cant, pr.getPrecio(), pr.getPrecio().multiply(java.math.BigDecimal.valueOf(cant))});
    }

    void crearPedido() {
        try {
            // Lectura de estado de la UI en el hilo principal
            Mesa mesa = (Mesa) mesas.getSelectedItem();
            Mesero mesero = (Mesero) meseros.getSelectedItem();
            Cliente cliente = (Cliente) clientes.getSelectedItem();
            
            if (mesa == null || mesero == null || detModel.getRowCount() == 0) {
                Ui.msg(this, "Selecciona mesa, mesero y agrega productos");
                return;
            }
            
            List<DetallePedido> detalles = new ArrayList<>();
            for (int i = 0; i < detModel.getRowCount(); i++) {
                detalles.add(new DetallePedido(
                    Integer.parseInt(detModel.getValueAt(i, 0).toString()), 
                    Integer.parseInt(detModel.getValueAt(i, 2).toString()), 
                    new java.math.BigDecimal(detModel.getValueAt(i, 3).toString())
                ));
            }
            
            Integer clienteId = (cliente == null || cliente.getId() == 0) ? null : cliente.getId();
            int idMesa = mesa.getId();
            int idMesero = mesero.getId();

            loader.setVisible(true);
            SwingWorker<Integer, Void> worker = new SwingWorker<>() {
                @Override
                protected Integer doInBackground() throws Exception {
                    return c.crearPedido(idMesa, idMesero, clienteId, detalles);
                }

                @Override
                protected void done() {
                    try {
                        int idGenerado = get();
                        Ui.msg(PedidosPanel.this, "Pedido creado con ID: " + idGenerado);
                        detModel.setRowCount(0);
                        refrescarCombos();
                        cargarPedidos();
                    } catch (Exception e) {
                        Ui.err(PedidosPanel.this, new Exception("Error al crear pedido: " + e.getMessage()));
                    } finally {
                        loader.setVisible(false);
                    }
                }
            };
            worker.execute();
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void cargarPedidos() {
        loader.setVisible(true);
        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                return c.pedidos();
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> pedidos = get();
                    pedModel.setRowCount(0);
                    for (Object[] r : pedidos) {
                        pedModel.addRow(r);
                    }
                } catch (Exception e) {
                    Ui.err(PedidosPanel.this, new Exception("Error al cargar pedidos: " + e.getMessage()));
                } finally {
                    loader.setVisible(false);
                }
            }
        };
        worker.execute();
    }

    void verDetalle() {
        try {
            int id = Ui.id(pedModel, pedTable);
            if (id == 0) return;

            loader.setVisible(true);
            SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<Object[]> doInBackground() throws Exception {
                    return c.detallePedido(id);
                }

                @Override
                protected void done() {
                    try {
                        List<Object[]> detalles = get();
                        verDetModel.setRowCount(0);
                        for (Object[] r : detalles) {
                            verDetModel.addRow(r);
                        }
                    } catch (Exception e) {
                        Ui.err(PedidosPanel.this, new Exception("Error al cargar detalle: " + e.getMessage()));
                    } finally {
                        loader.setVisible(false);
                    }
                }
            };
            worker.execute();
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }

    void cambiarEstado() {
        try {
            int id = Ui.id(pedModel, pedTable);
            if (id == 0) return;
            
            String s = (String) JOptionPane.showInputDialog(this, "Nuevo estado", "Estado", JOptionPane.QUESTION_MESSAGE, null, new String[]{"pendiente", "preparando", "servido", "cancelado", "pagado"}, "preparando");
            if (s != null) {
                loader.setVisible(true);
                SwingWorker<Void, Void> worker = new SwingWorker<>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        c.cambiarEstado(id, s);
                        return null;
                    }

                    @Override
                    protected void done() {
                        try {
                            get();
                            cargarPedidos();
                        } catch (Exception e) {
                            Ui.err(PedidosPanel.this, new Exception("Error al cambiar estado: " + e.getMessage()));
                        } finally {
                            loader.setVisible(false);
                        }
                    }
                };
                worker.execute();
            }
        } catch (Exception e) {
            Ui.err(this, e);
        }
    }
}