
package com.example.motorsureft.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ConexionBD {

    private static final Path CARPETA_DATOS = obtenerCarpetaDatos();
    private static final Path ARCHIVO_BD =
            CARPETA_DATOS.resolve("motorsur.db");

    private static final String URL =
            "jdbc:sqlite:" + ARCHIVO_BD.toAbsolutePath();

    private static boolean inicializada = false;

    private static Path obtenerCarpetaDatos() {
        String localAppData = System.getenv("LOCALAPPDATA");

        if (localAppData != null && !localAppData.isBlank()) {
            return Paths.get(localAppData, "EFT-MotorSur");
        }

        return Paths.get(
                System.getProperty("user.home"),
                ".eft-motorsur"
        );
    }

    private static void prepararBaseDatos() throws SQLException {
        try {
            Files.createDirectories(CARPETA_DATOS);

            // Conserva la base de datos existente si todavía
            // no hay una copia en la carpeta de datos del usuario.
            if (!Files.exists(ARCHIVO_BD)) {
                Path baseAnterior = Paths.get("motorsur.db");

                if (Files.exists(baseAnterior)) {
                    Files.copy(
                            baseAnterior,
                            ARCHIVO_BD,
                            StandardCopyOption.COPY_ATTRIBUTES
                    );
                }
            }

        } catch (Exception e) {
            throw new SQLException(
                    "No se pudo preparar la base de datos", e
            );
        }
    }

    public static Connection obtenerConexion() throws SQLException {

        prepararBaseDatos();

        Connection conn = DriverManager.getConnection(URL);

        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }

        if (!inicializada) {
            try {
                inicializarTablas(conn);
                inicializada = true;
            } catch (SQLException e) {
                conn.close();
                throw e;
            }
        }

        return conn;
    }

    private static void inicializarTablas(Connection conn)
            throws SQLException {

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
                            "FOREIGN KEY (propietario_id) " +
                            "REFERENCES propietarios(id) ON DELETE RESTRICT)"
            );
        }
    }
}
