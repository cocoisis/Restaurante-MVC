package com.restaurante.dao;

import com.restaurante.config.DatabaseConnection;
import com.restaurante.model.*;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class PedidoDAO {

    public int crearPedido(int mesaId, int meseroId, Integer clienteId, List<DetallePedido> detalles) throws SQLException {
        
        // --- 1. PROCESAMIENTO PARALELO EN MEMORIA ---
        BigDecimal totalCalculado = detalles.parallelStream()
            .map(det -> det.getPrecioUnitario().multiply(BigDecimal.valueOf(det.getCantidad())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // --- 2. TRANSACCIÓN A BASE DE DATOS ---
        Connection c = DatabaseConnection.getConnection();
        try {
            c.setAutoCommit(false);
            
            // Insertar el pedido maestro
            PreparedStatement p = c.prepareStatement("INSERT INTO pedidos(mesa_id,mesero_id,cliente_id,estado,total) VALUES(?,?,?,'pendiente',0) RETURNING id");
            p.setInt(1, mesaId);
            p.setInt(2, meseroId);
            if (clienteId == null) {
                p.setNull(3, Types.INTEGER);
            } else {
                p.setInt(3, clienteId);
            }
            ResultSet rs = p.executeQuery();
            rs.next();
            int pedidoId = rs.getInt(1);
            
            // Inserción en lote (Batch) secuencial (Requisito de JDBC)
            PreparedStatement d = c.prepareStatement("INSERT INTO detalle_pedido(pedido_id,producto_id,cantidad,precio_unitario) VALUES(?,?,?,?)");
            for (DetallePedido det : detalles) {
                d.setInt(1, pedidoId);
                d.setInt(2, det.getProductoId());
                d.setInt(3, det.getCantidad());
                d.setBigDecimal(4, det.getPrecioUnitario());
                d.addBatch(); 
            }
            d.executeBatch();
            
            // Actualizar el total que ya calculamos en paralelo previamente
            PreparedStatement u = c.prepareStatement("UPDATE pedidos SET total=? WHERE id=?");
            u.setBigDecimal(1, totalCalculado);
            u.setInt(2, pedidoId);
            u.executeUpdate();
            
            // Marcar mesa
            PreparedStatement m = c.prepareStatement("UPDATE mesas SET estado='ocupada' WHERE id=?");
            m.setInt(1, mesaId);
            m.executeUpdate();
            
            c.commit();
            return pedidoId;
            
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.close();
        }
    }

    public List<Object[]> listar() throws SQLException {
        List<Object[]> l = new ArrayList<>();
        String q = "SELECT p.id, p.fecha, p.estado, p.total, m.numero mesa, me.nombre||' '||me.apellido mesero, COALESCE(c.nombre,'Sin cliente') cliente FROM pedidos p JOIN mesas m ON m.id=p.mesa_id JOIN meseros me ON me.id=p.mesero_id LEFT JOIN clientes c ON c.id=p.cliente_id ORDER BY p.id DESC";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(q); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                l.add(new Object[]{rs.getInt("id"), rs.getTimestamp("fecha"), rs.getString("estado"), rs.getBigDecimal("total"), rs.getInt("mesa"), rs.getString("mesero"), rs.getString("cliente")});
            }
        }
        return l;
    }

    public List<Object[]> detalle(int pedidoId) throws SQLException {
        List<Object[]> l = new ArrayList<>();
        String q = "SELECT pr.nombre, d.cantidad, d.precio_unitario, d.subtotal FROM detalle_pedido d JOIN productos pr ON pr.id=d.producto_id WHERE d.pedido_id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    l.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getBigDecimal(3), rs.getBigDecimal(4)});
                }
            }
        }
        return l;
    }

    public void cambiarEstado(int pedidoId, String estado) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE pedidos SET estado=? WHERE id=?")) {
            ps.setString(1, estado);
            ps.setInt(2, pedidoId);
            ps.executeUpdate();
        }
    }
}