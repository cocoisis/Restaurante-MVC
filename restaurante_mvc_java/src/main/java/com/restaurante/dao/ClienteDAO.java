package com.restaurante.dao;

import com.restaurante.config.DatabaseConnection;
import com.restaurante.model.Cliente;
import java.sql.*;
import java.util.*;

public class ClienteDAO {

    public List<Cliente> listar() throws SQLException {
        List<Cliente> l = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM clientes ORDER BY id"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                l.add(new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("telefono"), rs.getString("email")));
            }
        }
        return l;
    }

    public void guardar(Cliente x) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO clientes(nombre,telefono,email) VALUES(?,?,?)")) {
            ps.setString(1, x.getNombre());
            ps.setString(2, x.getTelefono());
            ps.setString(3, x.getEmail());
            ps.executeUpdate();
        }
    }

    public void actualizar(Cliente x) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE clientes SET nombre=?,telefono=?,email=? WHERE id=?")) {
            ps.setString(1, x.getNombre());
            ps.setString(2, x.getTelefono());
            ps.setString(3, x.getEmail());
            ps.setInt(4, x.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM clientes WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
