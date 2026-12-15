package com.example.motorsureft.model;

import java.util.List;

public class Auto extends Vehiculo {
    public static final List<String> COMBUSTIBLES_VALIDOS = List.of("Bencina", "Diésel", "Eléctrico");
    private int numeroPuertas;
    private String combustible;

    public Auto(int id, String patente, String marca, String modelo,
                int anioFabricacion, int kilometraje, EstadoVehiculo estado,
                String rutaImagen, Propietario propietario,
                int numeroPuertas, String combustible) {
        super(id, patente, marca, modelo, anioFabricacion, kilometraje, estado, rutaImagen, propietario);
        setNumeroPuertas(numeroPuertas);
        setCombustible(combustible);
    }

    @Override
    public String getTipo() {
        return "Auto";
    }

    @Override
    protected boolean validarFormatoPatente(String patente) {
        return patente.matches("^[A-Z]{4}\\d{2}$") || patente.matches("^[A-Z]{2}\\d{4}$");
    }

    @Override
    protected String getMensajeFormatoPatente() {
        return "Patente de Auto inválida. Debe tener 4 letras y 2 dígitos (BCDF12) o 2 letras y 4 dígitos (AB1234).";
    }

    @Override
    public double calcularCostoMantencion() {
        double base = 45000.0;
        if ("Diésel".equalsIgnoreCase(combustible)) {
            return base + 12000.0;
        } else if ("Eléctrico".equalsIgnoreCase(combustible)) {
            return base - 10000.0;
        }
        return base;
    }

    @Override
    public String generarDetalleOrden() {
        return String.format("Auto %s %s (%d) | %d puertas | Combustible: %s",
                getMarca(), getModelo(), getAnioFabricacion(), numeroPuertas, combustible);
    }

    public int getNumeroPuertas() { return numeroPuertas; }
    public void setNumeroPuertas(int numeroPuertas) {
        if (numeroPuertas < 2 || numeroPuertas > 5) {
            throw new IllegalArgumentException("La cantidad de puertas del auto debe estar entre 2 y 5.");
        }
        this.numeroPuertas = numeroPuertas;
    }

    public String getCombustible() { return combustible; }
    public void setCombustible(String combustible) {
        if (combustible == null || !COMBUSTIBLES_VALIDOS.contains(combustible)) {
            throw new IllegalArgumentException("Combustible inválido. Seleccione: Bencina, Diésel o Eléctrico.");
        }
        this.combustible = combustible;
    }
}
