package com.example.motorsureft.model;

import java.util.List;

public class Motocicleta extends Vehiculo {
    public static final List<String> USOS_VALIDOS = List.of("Urbana", "Deportiva", "Todoterreno");
    private int cilindrada;
    private String tipoUso;

    public Motocicleta(int id, String patente, String marca, String modelo,
                       int anioFabricacion, int kilometraje, EstadoVehiculo estado,
                       String rutaImagen, Propietario propietario,
                       int cilindrada, String tipoUso) {
        super(id, patente, marca, modelo, anioFabricacion, kilometraje, estado, rutaImagen, propietario);
        setCilindrada(cilindrada);
        setTipoUso(tipoUso);
    }

    @Override
    public String getTipo() {
        return "Motocicleta";
    }

    @Override
    protected boolean validarFormatoPatente(String patente) {
        return patente.matches("^[A-Z]{3}\\d{2}$");
    }

    @Override
    protected String getMensajeFormatoPatente() {
        return "Patente de Motocicleta inválida. Debe tener 3 letras y 2 dígitos (ej: BCD12).";
    }

    @Override
    public double calcularCostoMantencion() {
        double base = 28000.0;
        return (cilindrada > 250) ? base + 7000.0 : base;
    }

    @Override
    public String generarDetalleOrden() {
        return String.format("Moto %s %s (%d) | %d cc | Uso: %s",
                getMarca(), getModelo(), getAnioFabricacion(), cilindrada, tipoUso);
    }

    public int getCilindrada() { return cilindrada; }
    public void setCilindrada(int cilindrada) {
        if (cilindrada < 50 || cilindrada > 2000) {
            throw new IllegalArgumentException("La cilindrada debe estar entre 50 y 2.000 cc.");
        }
        this.cilindrada = cilindrada;
    }

    public String getTipoUso() { return tipoUso; }
    public void setTipoUso(String tipoUso) {
        if (tipoUso == null || !USOS_VALIDOS.contains(tipoUso)) {
            throw new IllegalArgumentException("Tipo de uso inválido. Seleccione: Urbana, Deportiva o Todoterreno.");
        }
        this.tipoUso = tipoUso;
    }
}
