package com.restaurante.dao;

import com.restaurante.config.DatabaseConnection;
import com.restaurante.model.Mesero;
import java.sql.*;
import java.util.*;

public class MeseroDAO {

    public List<Mesero> listar() throws SQLException {
        List<Mesero> l = new ArrayList<>();
        String q = "SELECT * FROM meseros ORDER BY id";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(q); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                l.add(new Mesero(rs.getInt("id"), rs.getString("nombre"), rs.getString("apellido"), rs.getString("telefono"), rs.getString("email"), rs.getString("turno"), rs.getBoolean("activo")));
            }
        }
        return l;
    }

    public void guardar(Mesero m) throws SQLException {
        String q = "INSERT INTO meseros(nombre,apellido,telefono,email,turno,activo) VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getApellido());
            ps.setString(3, m.getTelefono());
            ps.setString(4, m.getEmail());
            ps.setString(5, m.getTurno());
            ps.setBoolean(6, m.isActivo());
            ps.executeUpdate();
        }
    }

    public void actualizar(Mesero m) throws SQLException {
        String q = "UPDATE meseros SET nombre=?,apellido=?,telefono=?,email=?,turno=?,activo=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getApellido());
            ps.setString(3, m.getTelefono());
            ps.setString(4, m.getEmail());
            ps.setString(5, m.getTurno());
            ps.setBoolean(6, m.isActivo());
            ps.setInt(7, m.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM meseros WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void asignarMesa(int meseroId, int mesaId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO mesero_mesa(mesero_id,mesa_id) VALUES(?,?) ON CONFLICT DO NOTHING")) {
            ps.setInt(1, meseroId);
            ps.setInt(2, mesaId);
            ps.executeUpdate();
        }
    }
}
