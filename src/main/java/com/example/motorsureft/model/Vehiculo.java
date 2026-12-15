package com.example.motorsureft.model;

import java.time.Year;

public abstract class Vehiculo implements Mantenible {
    private int id;
    private String patente;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private int kilometraje;
    private EstadoVehiculo estado;
    private String rutaImagen;
    private Propietario propietario;

    public Vehiculo(int id, String patente, String marca, String modelo,
                    int anioFabricacion, int kilometraje, EstadoVehiculo estado,
                    String rutaImagen, Propietario propietario) {
        this.id = id;
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setKilometraje(kilometraje);
        this.estado = (estado != null) ? estado : EstadoVehiculo.RECIBIDO;
        this.rutaImagen = rutaImagen;
        setPropietario(propietario);
    }

    public abstract String getTipo();
    protected abstract boolean validarFormatoPatente(String patente);
    protected abstract String getMensajeFormatoPatente();

    public void avanzarEstado() {
        EstadoVehiculo sig = this.estado.siguiente();
        if (sig == null) {
            throw new IllegalStateException("El vehículo ya está en estado Entregado y no puede avanzar más.");
        }
        this.estado = sig;
    }

    public boolean esEditableOEliminable() {
        return this.estado != EstadoVehiculo.ENTREGADO;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPatente() { return patente; }
    public void setPatente(String patente) {
        if (patente == null || patente.trim().isEmpty()) {
            throw new IllegalArgumentException("La patente es obligatoria.");
        }
        String p = patente.trim().toUpperCase();
        if (!validarFormatoPatente(p)) {
            throw new IllegalArgumentException(getMensajeFormatoPatente());
        }
        this.patente = p;
    }

    public String getMarca() { return marca; }
    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca del vehículo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo del vehículo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() { return anioFabricacion; }
    public void setAnioFabricacion(int anioFabricacion) {
        int anioActual = Year.now().getValue();
        if (anioFabricacion < 1980 || anioFabricacion > anioActual) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1980 y " + anioActual + ".");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public int getKilometraje() { return kilometraje; }
    public void setKilometraje(int kilometraje) {
        if (kilometraje < 0) {
            throw new IllegalArgumentException("El kilometraje no puede ser negativo.");
        }
        this.kilometraje = kilometraje;
    }

    public EstadoVehiculo getEstado() { return estado; }
    public void setEstado(EstadoVehiculo estado) { this.estado = estado; }

    public String getRutaImagen() { return rutaImagen; }
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; }

    public Propietario getPropietario() { return propietario; }
    public void setPropietario(Propietario propietario) {
        if (propietario == null) {
            throw new IllegalArgumentException("Debe asociar un propietario válido al vehículo.");
        }
        this.propietario = propietario;
    }
}
