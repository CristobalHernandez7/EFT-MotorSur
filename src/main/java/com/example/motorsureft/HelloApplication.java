package com.example.motorsureft;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-view.fxml"));

        Rectangle2D pantalla = Screen.getPrimary().getVisualBounds();
        double ancho = Math.min(1180, pantalla.getWidth() * 0.94);
        double alto = Math.min(720, pantalla.getHeight() * 0.92);

        Scene scene = new Scene(fxmlLoader.load(), ancho, alto);
        scene.getStylesheets().add(HelloApplication.class.getResource("estilos.css").toExternalForm());

        stage.setTitle("Taller Mecánico MotorSur — Sistema de Gestión");
        stage.setScene(scene);
        stage.setMinWidth(860);
        stage.setMinHeight(560);


        if (pantalla.getWidth() <= 1366) {
            stage.setMaximized(true);
        }

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}