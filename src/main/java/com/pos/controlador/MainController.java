package com.pos.controlador;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.pos.modelo.GestorPOS;
import com.pos.util.InicializadorBD;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML private ImageView imgLogo;
    @FXML private Label lblTituloSeccion;
    @FXML private Label lblFechaHora;
    @FXML private Label lblEstadoBD;
    @FXML private StackPane contenedorCentral;

    @FXML private Button btnInicio;
    @FXML private Button btnVentas;
    @FXML private Button btnProductos;
    @FXML private Button btnInventario;
    @FXML private Button btnDevoluciones;
    @FXML private Button btnReportes;
    @FXML private Button btnIA;

    private List<Button> botonesNav;

    @FXML
    public void initialize() {
        botonesNav = List.of(btnInicio, btnVentas, btnProductos, btnInventario, btnDevoluciones, btnReportes, btnIA);

        File logo = new File(InicializadorBD.RUTA_LOGO);
        if (logo.exists()) {
            imgLogo.setImage(new Image(logo.toURI().toString()));
        }

        lblFechaHora.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));

        boolean conectado = GestorPOS.getInstancia().getConexion() != null;
        lblEstadoBD.setText(conectado ? "BD Access: Conectada" : "BD Access: Sin conexion");

        abrirInicio();
    }

    @FXML
    public void abrirInicio() {
        marcarActivo(btnInicio, "Panel Principal - Abarrotes Blanco");
        GestorPOS gestor = GestorPOS.getInstancia();

        int totalProductos = gestor.listar().size();
        int totalCategorias = gestor.listarCategorias().size();
        int stockBajo = gestor.listarProductosStockBajo().size();
        int totalVentas = gestor.listarVentas().size();

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        grid.setPadding(new Insets(10));

        grid.add(crearTarjeta("Productos Activos", String.valueOf(totalProductos)), 0, 0);
        grid.add(crearTarjeta("Categorias", String.valueOf(totalCategorias)), 1, 0);
        grid.add(crearTarjeta("Alertas Stock Bajo", String.valueOf(stockBajo)), 0, 1);
        grid.add(crearTarjeta("Ventas Registradas", String.valueOf(totalVentas)), 1, 1);

        VBox panel = new VBox(20);
        Label bienvenida = new Label("Bienvenido al Sistema Punto de Venta de Abarrotes Blanco");
        bienvenida.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label instrucciones = new Label("Seleccione un modulo en el menu lateral para comenzar.");
        panel.getChildren().addAll(bienvenida, instrucciones, grid);

        contenedorCentral.getChildren().setAll(panel);
    }

    @FXML
    public void abrirVentas() {
        marcarActivo(btnVentas, "Punto de Venta");
        cargarVista("/vistas/VentasView.fxml", "Punto de Venta");
    }

    @FXML
    public void abrirProductos() {
        marcarActivo(btnProductos, "Gestion de Productos");
        cargarVista("/vistas/ProductosView.fxml", "Productos");
    }

    @FXML
    public void abrirInventario() {
        marcarActivo(btnInventario, "Control de Inventario");
        cargarVista("/vistas/InventarioView.fxml", "Inventario");
    }

    @FXML
    public void abrirDevoluciones() {
        marcarActivo(btnDevoluciones, "Devoluciones");
        cargarVista("/vistas/DevolucionesView.fxml", "Devoluciones");
    }

    @FXML
    public void abrirReportes() {
        marcarActivo(btnReportes, "Reportes JasperReports");
        cargarVista("/vistas/ReportesView.fxml", "Reportes");
    }

    @FXML
    public void abrirIA() {
        marcarActivo(btnIA, "Asistente Inteligente de Inventario y Ventas");
        cargarVista("/vistas/IAView.fxml", "Asistente IA");
    }

    private void cargarVista(String rutaFxml, String nombreModulo) {
        URL recurso = getClass().getResource(rutaFxml);
        if (recurso == null) {
            Label aviso = new Label("Modulo pendiente de crear: " + nombreModulo);
            aviso.setStyle("-fx-font-size: 15px; -fx-text-fill: #5d6d7e;");
            contenedorCentral.getChildren().setAll(aviso);
            return;
        }
        try {
            Node vista = FXMLLoader.load(recurso);
            contenedorCentral.getChildren().setAll(vista);
        } catch (IOException e) {
            Label error = new Label("Error al cargar " + nombreModulo + ": " + e.getMessage());
            contenedorCentral.getChildren().setAll(error);
            e.printStackTrace();
        }
    }

    private void marcarActivo(Button activo, String titulo) {
        lblTituloSeccion.setText(titulo);
        for (Button b : botonesNav) {
            b.getStyleClass().remove("nav-btn-activo");
        }
        activo.getStyleClass().add("nav-btn-activo");
    }

    private VBox crearTarjeta(String titulo, String valor) {
        VBox card = new VBox(8);
        card.setPrefSize(260, 110);
        card.getStyleClass().add("card");
        Label lblT = new Label(titulo);
        lblT.getStyleClass().add("card-titulo");
        Label lblV = new Label(valor);
        lblV.getStyleClass().add("card-valor");
        card.getChildren().addAll(lblT, lblV);
        return card;
    }
}