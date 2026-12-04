package com.pos;

import java.io.IOException;

import com.pos.util.InicializadorBD;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        InicializadorBD.inicializarTodo();
        mostrarLogin();
    }

    public static void mostrarLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/vistas/LoginView.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 420, 460);
            primaryStage.setTitle("Abarrotes Blanco - Inicio de Sesion");
            primaryStage.setResizable(false);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void mostrarVentanaPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/vistas/MainView.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1200, 720);
            if (MainApp.class.getResource("/estilos/estilos.css") != null) {
                scene.getStylesheets().add(MainApp.class.getResource("/estilos/estilos.css").toExternalForm());
            }
            primaryStage.setTitle("Abarrotes Blanco - Sistema Punto de Venta");
            primaryStage.setResizable(true);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}