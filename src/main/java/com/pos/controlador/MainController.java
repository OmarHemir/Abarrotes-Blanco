package com.pos.controlador;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.pos.MainApp;
import com.pos.modelo.GestorPOS;
import com.pos.modelo.entidades.Usuario;
import com.pos.util.InicializadorBD;
import com.pos.util.Sesion;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainController {

    @FXML private ImageView imgLogo;
    @FXML private Label lblTituloModulo;
    @FXML private Label lblFecha;
    @FXML private Label lblUsuarioActivo;
    @FXML private StackPane contenedorCentral;

    @FXML private Button btnInicio;
    @FXML private Button btnVentas;
    @FXML private Button btnProductos;
    @FXML private Button btnInventario;
    @FXML private Button btnDevoluciones;
    @FXML private Button btnReportes;
    @FXML private Button btnIA;

    private final GestorPOS gestor = GestorPOS.getInstancia();

    @FXML
    public void initialize() {
        File logo = new File(InicializadorBD.RUTA_LOGO);
        if (logo.exists()) {
            imgLogo.setImage(new Image(logo.toURI().toString()));
        }

        lblFecha.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        aplicarPermisosPorRol();
        irInicio();
    }

    private void aplicarPermisosPorRol() {
        Usuario u = Sesion.getUsuarioActual();
        if (u == null) {
            return;
        }
        lblUsuarioActivo.setText(u.getNombreCompleto() + "\n(" + u.getRol() + ")");

        boolean esAdmin = u.esAdmin();
        configurarVisibilidad(btnProductos, esAdmin);
        configurarVisibilidad(btnInventario, esAdmin);
        configurarVisibilidad(btnDevoluciones, esAdmin);
        configurarVisibilidad(btnReportes, esAdmin);
        configurarVisibilidad(btnIA, esAdmin);
    }

    private void configurarVisibilidad(Button btn, boolean visible) {
        btn.setVisible(visible);
        btn.setManaged(visible);
    }

    private void marcarActivo(Button activo) {
        Button[] todos = {btnInicio, btnVentas, btnProductos, btnInventario, btnDevoluciones, btnReportes, btnIA};
        for (Button b : todos) {
            b.getStyleClass().remove("nav-btn-activo");
        }
        if (activo != null && !activo.getStyleClass().contains("nav-btn-activo")) {
            activo.getStyleClass().add("nav-btn-activo");
        }
    }

    private void cargarVista(String fxml, String titulo, Button boton) {
        lblTituloModulo.setText(titulo);
        marcarActivo(boton);
        try {
            if (getClass().getResource(fxml) == null) {
                mostrarMensajeCentro("Modulo pendiente de crear: " + titulo);
                return;
            }
            Node vista = FXMLLoader.load(getClass().getResource(fxml));
            contenedorCentral.getChildren().setAll(vista);
        } catch (IOException e) {
            mostrarMensajeCentro("Error al cargar " + titulo + ":\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarMensajeCentro(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-font-size: 15px; -fx-text-fill: #5d6d7e;");
        contenedorCentral.getChildren().setAll(lbl);
    }

    @FXML
    public void irInicio() {
        lblTituloModulo.setText("Panel Principal");
        marcarActivo(btnInicio);

        int totalProductos = gestor.listar().size();
        int totalCategorias = gestor.listarCategorias().size();
        int stockBajo = gestor.listarProductosStockBajo().size();
        int totalVentas = gestor.listarVentas().size();

        HBox filaTarjetas = new HBox(16);
        filaTarjetas.setAlignment(Pos.CENTER_LEFT);
        filaTarjetas.getChildren().addAll(
                crearTarjetaKPI("Productos Activos", String.valueOf(totalProductos), "#1b4f72"),
                crearTarjetaKPI("Categorias", String.valueOf(totalCategorias), "#2874a6"),
                crearTarjetaKPI("Alertas Stock Bajo", String.valueOf(stockBajo), stockBajo > 0 ? "#c0392b" : "#1e8449"),
                crearTarjetaKPI("Ventas Registradas", String.valueOf(totalVentas), "#1e8449")
        );

        String rolTexto = Sesion.esAdministrador()
                ? "Acceso completo de Administrador a todos los modulos."
                : "Acceso de Cajero habilitado para Punto de Venta.";

        Label bienvenida = new Label("Bienvenido a Abarrotes Blanco POS");
        bienvenida.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1b4f72;");

        Label detalle = new Label(rolTexto);
        detalle.setStyle("-fx-font-size: 14px; -fx-text-fill: #5d6d7e;");

        VBox panel = new VBox(18, bienvenida, detalle, filaTarjetas);
        panel.setPadding(new Insets(10));
        contenedorCentral.getChildren().setAll(panel);
    }

    private VBox crearTarjetaKPI(String titulo, String valor, String colorHex) {
        Label lblVal = new Label(valor);
        lblVal.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        Label lblTit = new Label(titulo);
        lblTit.setStyle("-fx-font-size: 13px; -fx-text-fill: #5d6d7e;");

        VBox card = new VBox(6, lblVal, lblTit);
        card.setPrefWidth(210);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("card");
        return card;
    }

    @FXML public void irVentas() { cargarVista("/vistas/VentasView.fxml", "Punto de Venta", btnVentas); }
    @FXML public void irProductos() { cargarVista("/vistas/ProductosView.fxml", "Gestion de Productos", btnProductos); }
    @FXML public void irInventario() { cargarVista("/vistas/InventarioView.fxml", "Control de Inventario", btnInventario); }
    @FXML public void irDevoluciones() { cargarVista("/vistas/DevolucionesView.fxml", "Devoluciones", btnDevoluciones); }
    @FXML public void irReportes() { cargarVista("/vistas/ReportesView.fxml", "Reportes JasperReports", btnReportes); }
    @FXML public void irIA() { cargarVista("/vistas/IAView.fxml", "Asistente Inteligente de Inventario y Ventas", btnIA); }

    @FXML
    public void cerrarSesion() {
        Sesion.cerrar();
        MainApp.mostrarLogin();
    }
}