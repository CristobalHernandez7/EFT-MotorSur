package com.example.motorsureft.model;

public class Propietario {
    private int id;
    private String rut;
    private String nombre;
    private String telefono;

    public Propietario() {}

    public Propietario(int id, String rut, String nombre, String telefono) {
        this.id = id;
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public Propietario(String rut, String nombre, String telefono) {
        this(0, rut, nombre, telefono);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRut() { return rut; }
    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del propietario es obligatorio.");
        }
        String limpio = rut.trim().toUpperCase();
        if (!validarRutChileno(limpio)) {
            throw new IllegalArgumentException("RUT inválido. Formato esperado: 12.345.678-9 o 12345678-9.");
        }
        this.rut = formatearRut(limpio);
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre completo debe tener al menos 3 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos (ej: 987654321).");
        }
        this.telefono = telefono.trim();
    }

    public static boolean validarRutChileno(String rut) {
        String r = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (!r.matches("\\d{7,8}[0-9K]")) return false;
        int cuerpo = Integer.parseInt(r.substring(0, r.length() - 1));
        char dv = r.charAt(r.length() - 1);
        int m = 0, s = 1;
        for (; cuerpo != 0; cuerpo /= 10) {
            s = (s + cuerpo % 10 * (9 - m++ % 6)) % 11;
        }
        char dvEsperado = (char) (s != 0 ? s + 47 : 75);
        return dv == dvEsperado;
    }

    public static String formatearRut(String rut) {
        String r = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        String cuerpo = r.substring(0, r.length() - 1);
        String dv = r.substring(r.length() - 1);
        StringBuilder sb = new StringBuilder(cuerpo);
        for (int i = sb.length() - 3; i > 0; i -= 3) {
            sb.insert(i, '.');
        }
        return sb + "-" + dv;
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
