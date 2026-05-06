package com.restaurante.dao;

import com.restaurante.config.DatabaseConnection;
import com.restaurante.model.Mesa;
import java.sql.*;
import java.util.*;

public class MesaDAO {

    public List<Mesa> listar() throws SQLException {
        List<Mesa> l = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM mesas ORDER BY numero"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                l.add(new Mesa(rs.getInt("id"), rs.getInt("numero"), rs.getInt("capacidad"), rs.getString("estado"), rs.getString("ubicacion")));
            }
        }
        return l;
    }

    public void guardar(Mesa m) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO mesas(numero,capacidad,estado,ubicacion) VALUES(?,?,?,?)")) {
            ps.setInt(1, m.getNumero());
            ps.setInt(2, m.getCapacidad());
            ps.setString(3, m.getEstado());
            ps.setString(4, m.getUbicacion());
            ps.executeUpdate();
        }
    }

    public void actualizar(Mesa m) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE mesas SET numero=?,capacidad=?,estado=?,ubicacion=? WHERE id=?")) {
            ps.setInt(1, m.getNumero());
            ps.setInt(2, m.getCapacidad());
            ps.setString(3, m.getEstado());
            ps.setString(4, m.getUbicacion());
            ps.setInt(5, m.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM mesas WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
