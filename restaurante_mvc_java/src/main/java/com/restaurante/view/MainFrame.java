package com.restaurante.view;

import com.restaurante.controller.RestauranteController;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Restaurante MVC - Java + PostgreSQL");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        RestauranteController c = new RestauranteController();
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Meseros", new MeserosPanel(c));
        tabs.add("Mesas", new MesasPanel(c));
        tabs.add("Clientes", new ClientesPanel(c));
        tabs.add("Productos", new ProductosPanel(c));
        tabs.add("Pedidos", new PedidosPanel(c));
        add(tabs, BorderLayout.CENTER);
    }
}
