package com.example.motorsureft.repository;

import com.example.motorsureft.dao.PropietarioDAO;
import com.example.motorsureft.dao.VehiculoDAO;
import com.example.motorsureft.model.*;
import java.sql.SQLException;
import java.util.List;

public class TallerRepository {
    private final PropietarioDAO propietarioDAO = new PropietarioDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();

    public List<Vehiculo> obtenerTodosLosVehiculos() throws SQLException {
        return vehiculoDAO.listarTodos();
    }

    public List<Propietario> obtenerTodosLosPropietarios() throws SQLException {
        return propietarioDAO.listarTodos();
    }

    public void registrarVehiculo(Vehiculo vehiculo) throws SQLException {
        if (vehiculoDAO.existePatente(vehiculo.getPatente())) {
            throw new IllegalArgumentException("Ya existe un vehículo registrado con la patente " + vehiculo.getPatente() + ".");
        }

        Propietario propGuardado = propietarioDAO.guardarOActualizar(vehiculo.getPropietario());
        vehiculo.setPropietario(propGuardado);

        List<Vehiculo> actuales = vehiculoDAO.listarTodos();

        long delPropietario = actuales.stream()
                .filter(v -> v.getPropietario().getRut().equalsIgnoreCase(propGuardado.getRut()))
                .count();
        if (delPropietario >= 3) {
            throw new IllegalStateException("El propietario " + propGuardado.getNombre() + " ya alcanzó el máximo de 3 vehículos registrados.");
        }

        validarCuposTaller(actuales, vehiculo.getTipo());

        vehiculoDAO.insertar(vehiculo);
    }

    public void editarVehiculo(Vehiculo vehiculo) throws SQLException {
        if (!vehiculo.esEditableOEliminable()) {
            throw new IllegalStateException("Un vehículo en estado 'Entregado' no puede modificarse.");
        }
        Propietario propGuardado = propietarioDAO.guardarOActualizar(vehiculo.getPropietario());
        vehiculo.setPropietario(propGuardado);
        vehiculoDAO.actualizar(vehiculo);
    }

    public void avanzarEstadoVehiculo(Vehiculo vehiculo) throws SQLException {
        vehiculo.avanzarEstado();
        vehiculoDAO.actualizarEstado(vehiculo.getId(), vehiculo.getEstado());
    }

    public void eliminarVehiculo(Vehiculo vehiculo) throws SQLException {
        if (!vehiculo.esEditableOEliminable()) {
            throw new IllegalStateException("No se puede eliminar un vehículo que ya fue 'Entregado'.");
        }
        vehiculoDAO.eliminar(vehiculo.getId());
    }

    private void validarCuposTaller(List<Vehiculo> actuales, String tipo) {
        long activosDelTipo = actuales.stream()
                .filter(v -> v.getEstado() != EstadoVehiculo.ENTREGADO)
                .filter(v -> v.getTipo().equalsIgnoreCase(tipo))
                .count();

        int limite = switch (tipo) {
            case "Auto" -> 10;
            case "Motocicleta" -> 6;
            case "Camión" -> 3;
            default -> 10;
        };

        if (activosDelTipo >= limite) {
            throw new IllegalStateException("Sin cupos disponibles en taller para " + tipo + " (máximo " + limite + " activos).");
        }
    }
}