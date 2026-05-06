package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import com.restaurante.model.Cliente;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

class ClientesPanel extends JPanel {

    RestauranteController c;
    DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Nombre", "Teléfono", "Email"}, 0);
    JTable table = new JTable(model);
    JTextField id = Ui.txt(3), nombre = Ui.txt(18), tel = Ui.txt(10), email = Ui.txt(16);
    
    // Instanciamos el loader para el feedback visual
    JProgressBar loader = Ui.loader();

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
        
        // Agregamos el loader en la parte inferior de la vista
        add(loader, BorderLayout.SOUTH);

        g.addActionListener(e -> guardar());
        n.addActionListener(e -> limpiar());
        b.addActionListener(e -> borrar());
        table.getSelectionModel().addListSelectionListener(e -> seleccionar());
        
        cargar();
    }

    void cargar() {
        loader.setVisible(true);
        SwingWorker<List<Cliente>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Cliente> doInBackground() throws Exception {
                // Tarea paralela: Consulta pesada a la base de datos
                return c.clientes();
            }

            @Override
            protected void done() {
                try {
                    List<Cliente> clientes = get(); // Obtiene el resultado o lanza la excepción
                    model.setRowCount(0);
                    for (Cliente x : clientes) {
                        model.addRow(new Object[]{x.getId(), x.getNombre(), x.getTelefono(), x.getEmail()});
                    }
                } catch (Exception e) {
                    Ui.err(ClientesPanel.this, new Exception("Error al cargar clientes: " + e.getMessage()));
                } finally {
                    loader.setVisible(false);
                }
            }
        };
        worker.execute();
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
            // 1. Leemos los datos de la UI en el hilo principal
            int i = id.getText().isBlank() ? 0 : Integer.parseInt(id.getText());
            Cliente clienteAGuardar = new Cliente(i, nombre.getText(), tel.getText(), email.getText());
            
            loader.setVisible(true);
            
            // 2. Lanzamos el hilo secundario para guardar
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    c.guardarCliente(clienteAGuardar);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get(); // Verifica si hubo errores durante el guardado
                        limpiar();
                        cargar(); // Llama a cargar, que a su vez maneja su propio hilo y loader
                    } catch (Exception e) {
                        Ui.err(ClientesPanel.this, new Exception("Error al guardar: " + e.getMessage()));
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

    void borrar() {
        try {
            // 1. Leemos la fila seleccionada en el hilo principal
            int i = Ui.id(model, table);
            if (i > 0) {
                loader.setVisible(true);
                
                // 2. Lanzamos el hilo secundario para borrar
                SwingWorker<Void, Void> worker = new SwingWorker<>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        c.borrarCliente(i);
                        return null;
                    }

                    @Override
                    protected void done() {
                        try {
                            get(); // Verifica si hubo errores
                            limpiar();
                            cargar();
                        } catch (Exception e) {
                            Ui.err(ClientesPanel.this, new Exception("Error al eliminar: " + e.getMessage()));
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

    void limpiar() {
        id.setText("");
        nombre.setText("");
        tel.setText("");
        email.setText("");
    }
}