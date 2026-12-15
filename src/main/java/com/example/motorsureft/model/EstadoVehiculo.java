package com.example.motorsureft.model;

public enum EstadoVehiculo {
    RECIBIDO("Recibido"),
    EN_REPARACION("En reparación"),
    LISTO("Listo"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoVehiculo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoVehiculo siguiente() {
        return switch (this) {
            case RECIBIDO -> EN_REPARACION;
            case EN_REPARACION -> LISTO;
            case LISTO -> ENTREGADO;
            case ENTREGADO -> null;
        };
    }

    public static EstadoVehiculo desdeEtiqueta(String texto) {
        for (EstadoVehiculo e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto) || e.name().equalsIgnoreCase(texto)) {
                return e;
            }
        }
        return RECIBIDO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}