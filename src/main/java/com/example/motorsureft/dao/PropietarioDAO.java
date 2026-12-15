package com.example.motorsureft.dao;

import com.example.motorsureft.model.Propietario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PropietarioDAO {

    public Propietario buscarPorRut(String rutFormateado) throws SQLException {
        String sql = "SELECT id, rut, nombre, telefono FROM propietarios WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutFormateado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Propietario(
                            rs.getInt("id"),
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono")
                    );
                }
            }
        }
        return null;
    }

    public List<Propietario> listarTodos() throws SQLException {
        List<Propietario> lista = new ArrayList<>();
        String sql = "SELECT id, rut, nombre, telefono FROM propietarios ORDER BY nombre ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Propietario(
                        rs.getInt("id"),
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                ));
            }
        }
        return lista;
    }

    public Propietario guardarOActualizar(Propietario p) throws SQLException {
        Propietario existente = buscarPorRut(p.getRut());
        if (existente != null) {
            String sqlUpdate = "UPDATE propietarios SET nombre = ?, telefono = ? WHERE id = ?";
            try (Connection conn = ConexionBD.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setString(1, p.getNombre());
                ps.setString(2, p.getTelefono());
                ps.setInt(3, existente.getId());
                ps.executeUpdate();
            }
            p.setId(existente.getId());
            return p;
        } else {
            String sqlInsert = "INSERT INTO propietarios (rut, nombre, telefono) VALUES (?, ?, ?)";
            try (Connection conn = ConexionBD.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, p.getRut());
                ps.setString(2, p.getNombre());
                ps.setString(3, p.getTelefono());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setId(keys.getInt(1));
                    }
                }
            }
            return p;
        }
    }
}
