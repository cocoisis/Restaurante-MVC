package com.restaurante.controller;

import com.restaurante.dao.*;
import com.restaurante.model.*;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RestauranteController {

    public final MeseroDAO meseroDAO = new MeseroDAO();
    public final MesaDAO mesaDAO = new MesaDAO();
    public final ClienteDAO clienteDAO = new ClienteDAO();
    public final ProductoDAO productoDAO = new ProductoDAO();
    public final PedidoDAO pedidoDAO = new PedidoDAO();

    // --- FASE 3: GESTIÓN CONCURRENTE (POOL DE HILOS) ---
    // Creamos un Thread Pool fijo. Imagina que son 5 cocineros trabajando en paralelo.
    // Reciclarán los hilos para no saturar la memoria de la computadora.
    private final ExecutorService cocinaPool = Executors.newFixedThreadPool(5);

    public List<Mesero> meseros() throws SQLException {
        return meseroDAO.listar();
    }

    public List<Mesa> mesas() throws SQLException {
        return mesaDAO.listar();
    }

    public List<Cliente> clientes() throws SQLException {
        return clienteDAO.listar();
    }

    public List<Producto> productos() throws SQLException {
        return productoDAO.listar();
    }

    public void guardarMesero(Mesero m) throws SQLException {
        if (m.getId() == 0) {
            meseroDAO.guardar(m);
        } else {
            meseroDAO.actualizar(m);
        }
    }

    public void borrarMesero(int id) throws SQLException {
        meseroDAO.eliminar(id);
    }

    public void asignarMesa(int meseroId, int mesaId) throws SQLException {
        meseroDAO.asignarMesa(meseroId, mesaId);
    }

    public void guardarMesa(Mesa m) throws SQLException {
        if (m.getId() == 0) {
            mesaDAO.guardar(m);
        } else {
            mesaDAO.actualizar(m);
        }
    }

    public void borrarMesa(int id) throws SQLException {
        mesaDAO.eliminar(id);
    }

    public void guardarCliente(Cliente c) throws SQLException {
        if (c.getId() == 0) {
            clienteDAO.guardar(c);
        } else {
            clienteDAO.actualizar(c);
        }
    }

    public void borrarCliente(int id) throws SQLException {
        clienteDAO.eliminar(id);
    }

    public void guardarProducto(Producto p) throws SQLException {
        if (p.getId() == 0) {
            productoDAO.guardar(p);
        } else {
            productoDAO.actualizar(p);
        }
    }

    public void borrarProducto(int id) throws SQLException {
        productoDAO.eliminar(id);
    }

    public int crearPedido(int mesaId, int meseroId, Integer clienteId, List<DetallePedido> det) throws SQLException {
        return pedidoDAO.crearPedido(mesaId, meseroId, clienteId, det);
    }

    public List<Object[]> pedidos() throws SQLException {
        return pedidoDAO.listar();
    }

    public List<Object[]> detallePedido(int id) throws SQLException {
        return pedidoDAO.detalle(id);
    }

    // --- LÓGICA CONCURRENTE INTERCEPTADA AQUÍ ---
    public void cambiarEstado(int id, String estado) throws SQLException {
        // 1. Guardamos el estado inicial en la base de datos
        pedidoDAO.cambiarEstado(id, estado);

        // 2. Si el pedido entra a cocina, lanzamos la tarea paralela
        if ("preparando".equalsIgnoreCase(estado)) {
            simularPreparacionEnCocina(id);
        }
    }

    /**
     * Delega la preparación del pedido a un hilo independiente.
     */
    private void simularPreparacionEnCocina(int pedidoId) {
        cocinaPool.submit(() -> {
            String nombreHilo = Thread.currentThread().getName();
            try {
                System.out.println("[" + nombreHilo + "] INICIO: Preparando pedido #" + pedidoId);

                // Simulamos el tiempo que tarda la cocina (ej. 10 segundos)
                // Durante este tiempo, la UI sigue funcionando perfectamente.
                Thread.sleep(10000);

                // La cocina termina e impacta la BD automáticamente
                pedidoDAO.cambiarEstado(pedidoId, "servido");
                System.out.println("[" + nombreHilo + "] FIN: Pedido #" + pedidoId + " actualizado a 'servido'.");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[" + nombreHilo + "] Error: Preparación interrumpida.");
            } catch (SQLException e) {
                System.err.println("[" + nombreHilo + "] Error de BD al servir pedido: " + e.getMessage());
            }
        });
    }

    /**
     * Método vital para evitar fugas de memoria. Deberás llamar a este método
     * desde MainFrame.java cuando se cierre la ventana principal.
     */
    public void apagarSistema() {
        if (cocinaPool != null && !cocinaPool.isShutdown()) {
            System.out.println("Cerrando la cocina (Pool de hilos)...");
            cocinaPool.shutdown();
        }
    }
}
