package com.example.motorsureft.dao;

import com.example.motorsureft.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT v.*, p.rut, p.nombre, p.telefono " +
                     "FROM vehiculos v " +
                     "INNER JOIN propietarios p ON v.propietario_id = p.id " +
                     "ORDER BY v.id DESC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearVehiculo(rs));
            }
        }
        return lista;
    }

    public boolean existePatente(String patente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM vehiculos WHERE patente = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patente.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO vehiculos (" +
                     "propietario_id, tipo, patente, marca, modelo, anio_fabricacion, " +
                     "kilometraje, estado, ruta_imagen, numero_puertas, combustible, " +
                     "cilindrada, tipo_uso, capacidad_carga, cantidad_ejes" +
                     ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getPropietario().getId());
            ps.setString(2, v.getTipo());
            ps.setString(3, v.getPatente());
            ps.setString(4, v.getMarca());
            ps.setString(5, v.getModelo());
            ps.setInt(6, v.getAnioFabricacion());
            ps.setInt(7, v.getKilometraje());
            ps.setString(8, v.getEstado().getEtiqueta());
            ps.setString(9, v.getRutaImagen());
            asignarCamposEspecificos(ps, v);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    v.setId(keys.getInt(1));
                }
            }
        }
    }

    public void actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE vehiculos SET " +
                     "propietario_id = ?, marca = ?, modelo = ?, anio_fabricacion = ?, " +
                     "kilometraje = ?, ruta_imagen = ?, numero_puertas = ?, combustible = ?, " +
                     "cilindrada = ?, tipo_uso = ?, capacidad_carga = ?, cantidad_ejes = ? " +
                     "WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, v.getPropietario().getId());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setInt(4, v.getAnioFabricacion());
            ps.setInt(5, v.getKilometraje());
            ps.setString(6, v.getRutaImagen());

            if (v instanceof Auto) {
                Auto a = (Auto) v;
                ps.setInt(7, a.getNumeroPuertas());
                ps.setString(8, a.getCombustible());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.DOUBLE);
                ps.setNull(12, Types.INTEGER);
            } else if (v instanceof Motocicleta) {
                Motocicleta m = (Motocicleta) v;
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setInt(9, m.getCilindrada());
                ps.setString(10, m.getTipoUso());
                ps.setNull(11, Types.DOUBLE);
                ps.setNull(12, Types.INTEGER);
            } else if (v instanceof Camion) {
                Camion c = (Camion) v;
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setDouble(11, c.getCapacidadCarga());
                ps.setInt(12, c.getCantidadEjes());
            }
            ps.setInt(13, v.getId());
            ps.executeUpdate();
        }
    }

    public void actualizarEstado(int idVehiculo, EstadoVehiculo nuevoEstado) throws SQLException {
        String sql = "UPDATE vehiculos SET estado = ? WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.getEtiqueta());
            ps.setInt(2, idVehiculo);
            ps.executeUpdate();
        }
    }

    public void eliminar(int idVehiculo) throws SQLException {
        String sql = "DELETE FROM vehiculos WHERE id = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVehiculo);
            ps.executeUpdate();
        }
    }

    private void asignarCamposEspecificos(PreparedStatement ps, Vehiculo v) throws SQLException {
        if (v instanceof Auto) {
            Auto a = (Auto) v;
            ps.setInt(10, a.getNumeroPuertas());
            ps.setString(11, a.getCombustible());
            ps.setNull(12, Types.INTEGER);
            ps.setNull(13, Types.VARCHAR);
            ps.setNull(14, Types.DOUBLE);
            ps.setNull(15, Types.INTEGER);
        } else if (v instanceof Motocicleta) {
            Motocicleta m = (Motocicleta) v;
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
            ps.setInt(12, m.getCilindrada());
            ps.setString(13, m.getTipoUso());
            ps.setNull(14, Types.DOUBLE);
            ps.setNull(15, Types.INTEGER);
        } else if (v instanceof Camion) {
            Camion c = (Camion) v;
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.INTEGER);
            ps.setNull(13, Types.VARCHAR);
            ps.setDouble(14, c.getCapacidadCarga());
            ps.setInt(15, c.getCantidadEjes());
        }
    }

    private Vehiculo mapearVehiculo(ResultSet rs) throws SQLException {
        Propietario prop = new Propietario(
                rs.getInt("propietario_id"),
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );
        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        String patente = rs.getString("patente");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_fabricacion");
        int km = rs.getInt("kilometraje");
        EstadoVehiculo estado = EstadoVehiculo.desdeEtiqueta(rs.getString("estado"));
        String imagen = rs.getString("ruta_imagen");

        switch (tipo) {
            case "Auto":
                return new Auto(id, patente, marca, modelo, anio, km, estado, imagen, prop,
                        rs.getInt("numero_puertas"), rs.getString("combustible"));
            case "Motocicleta":
                return new Motocicleta(id, patente, marca, modelo, anio, km, estado, imagen, prop,
                        rs.getInt("cilindrada"), rs.getString("tipo_uso"));
            case "Camión":
                return new Camion(id, patente, marca, modelo, anio, km, estado, imagen, prop,
                        rs.getDouble("capacidad_carga"), rs.getInt("cantidad_ejes"));
            default:
                throw new SQLException("Tipo de vehículo desconocido: " + tipo);
        }
    }
}