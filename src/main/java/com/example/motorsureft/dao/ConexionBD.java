package com.example.motorsureft.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {
    private static final String URL = "jdbc:sqlite:motorsur.db";
    private static boolean inicializada = false;

    public static Connection obtenerConexion() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        if (!inicializada) {
            inicializarTablas(conn);
            inicializada = true;
        }
        return conn;
    }

    private static void inicializarTablas(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS propietarios (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "rut TEXT NOT NULL UNIQUE, " +
                            "nombre TEXT NOT NULL, " +
                            "telefono TEXT NOT NULL)"
            );
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS vehiculos (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "propietario_id INTEGER NOT NULL, " +
                            "tipo TEXT NOT NULL, " +
                            "patente TEXT NOT NULL UNIQUE, " +
                            "marca TEXT NOT NULL, " +
                            "modelo TEXT NOT NULL, " +
                            "anio_fabricacion INTEGER NOT NULL, " +
                            "kilometraje INTEGER NOT NULL, " +
                            "estado TEXT NOT NULL, " +
                            "ruta_imagen TEXT, " +
                            "numero_puertas INTEGER NULL, " +
                            "combustible TEXT NULL, " +
                            "cilindrada INTEGER NULL, " +
                            "tipo_uso TEXT NULL, " +
                            "capacidad_carga REAL NULL, " +
                            "cantidad_ejes INTEGER NULL, " +
                            "FOREIGN KEY (propietario_id) REFERENCES propietarios(id) ON DELETE RESTRICT)"
            );
        }
    }
}