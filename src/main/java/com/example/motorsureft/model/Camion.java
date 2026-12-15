package com.example.motorsureft.model;

public class Camion extends Vehiculo {
    private double capacidadCarga;
    private int cantidadEjes;

    public Camion(int id, String patente, String marca, String modelo,
                  int anioFabricacion, int kilometraje, EstadoVehiculo estado,
                  String rutaImagen, Propietario propietario,
                  double capacidadCarga, int cantidadEjes) {
        super(id, patente, marca, modelo, anioFabricacion, kilometraje, estado, rutaImagen, propietario);
        setCapacidadCarga(capacidadCarga);
        setCantidadEjes(cantidadEjes);
    }

    @Override
    public String getTipo() {
        return "Camión";
    }

    @Override
    protected boolean validarFormatoPatente(String patente) {
        return patente.matches("^[A-Z]{4}\\d{2}$") || patente.matches("^[A-Z]{2}\\d{4}$");
    }

    @Override
    protected String getMensajeFormatoPatente() {
        return "Patente de Camión inválida. Debe tener 4 letras y 2 dígitos (BCDF12) o 2 letras y 4 dígitos (AB1234).";
    }

    @Override
    public double calcularCostoMantencion() {
        return 80000.0 + (15000.0 * cantidadEjes);
    }

    @Override
    public String generarDetalleOrden() {
        return String.format("Camión %s %s (%d) | %.1f ton | %d ejes",
                getMarca(), getModelo(), getAnioFabricacion(), capacidadCarga, cantidadEjes);
    }

    public double getCapacidadCarga() { return capacidadCarga; }
    public void setCapacidadCarga(double capacidadCarga) {
        if (capacidadCarga <= 0 || capacidadCarga > 45) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor a 0 y hasta 45 toneladas.");
        }
        this.capacidadCarga = capacidadCarga;
    }

    public int getCantidadEjes() { return cantidadEjes; }
    public void setCantidadEjes(int cantidadEjes) {
        if (cantidadEjes < 2 || cantidadEjes > 9) {
            throw new IllegalArgumentException("La cantidad de ejes debe estar entre 2 y 9.");
        }
        this.cantidadEjes = cantidadEjes;
    }
}
