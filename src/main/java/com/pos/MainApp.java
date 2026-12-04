package com.pos;

import com.pos.modelo.GestorPOS;
import com.pos.util.InicializadorBD;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        InicializadorBD.inicializarTodo();

        Parent root = FXMLLoader.load(getClass().getResource("/vistas/MainView.fxml"));
        Scene scene = new Scene(root, 1220, 740);
        scene.getStylesheets().add(getClass().getResource("/estilos/estilos.css").toExternalForm());

        stage.setTitle("Abarrotes Blanco - Sistema Punto de Venta");
        stage.setScene(scene);
        stage.setMinWidth(1024);
        stage.setMinHeight(680);
        stage.show();
    }

    @Override
    public void stop() {
        GestorPOS.getInstancia().cerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}