package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Restaurante MVC - Java + PostgreSQL");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        
        // 1. Cambiamos el comportamiento por defecto para que no se cierre de golpe
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        RestauranteController c = new RestauranteController();
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Meseros", new MeserosPanel(c));
        tabs.add("Mesas", new MesasPanel(c));
        tabs.add("Clientes", new ClientesPanel(c));
        tabs.add("Productos", new ProductosPanel(c));
        tabs.add("Pedidos", new PedidosPanel(c));
        add(tabs, BorderLayout.CENTER);

        // 2. Interceptamos el evento de cierre de la ventana
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.out.println("Iniciando secuencia de apagado seguro...");
                
                // 3. Apagamos el Pool de hilos (nuestra "cocina virtual")
                c.apagarSistema();
                
                // 4. Cerramos la aplicación definitivamente
                System.out.println("Sistema apagado. ¡Adiós!");
                System.exit(0);
            }
        });
    }
}