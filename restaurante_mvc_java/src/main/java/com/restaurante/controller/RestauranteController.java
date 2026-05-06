package com.restaurante.controller;

import com.restaurante.dao.*;
import com.restaurante.model.*;
import java.sql.SQLException;
import java.util.*;

public class RestauranteController {

    public final MeseroDAO meseroDAO = new MeseroDAO();
    public final MesaDAO mesaDAO = new MesaDAO();
    public final ClienteDAO clienteDAO = new ClienteDAO();
    public final ProductoDAO productoDAO = new ProductoDAO();
    public final PedidoDAO pedidoDAO = new PedidoDAO();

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

    public void cambiarEstado(int id, String estado) throws SQLException {
        pedidoDAO.cambiarEstado(id, estado);
    }
}
