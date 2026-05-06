package com.restaurante.dao;

import com.restaurante.config.DatabaseConnection;
import com.restaurante.model.Producto;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class ProductoDAO {

    public List<Producto> listar() throws SQLException {
        List<Producto> l = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM productos ORDER BY id"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                l.add(new Producto(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"), rs.getBigDecimal("precio"), rs.getString("categoria"), rs.getBoolean("disponible")));
            }
        }
        return l;
    }

    public void guardar(Producto p) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO productos(nombre,descripcion,precio,categoria,disponible) VALUES(?,?,?,?,?)")) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecio());
            ps.setString(4, p.getCategoria());
            ps.setBoolean(5, p.isDisponible());
            ps.executeUpdate();
        }
    }

    public void actualizar(Producto p) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE productos SET nombre=?,descripcion=?,precio=?,categoria=?,disponible=? WHERE id=?")) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecio());
            ps.setString(4, p.getCategoria());
            ps.setBoolean(5, p.isDisponible());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM productos WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
