package com.pos.controlador;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

import com.pos.MainApp;
import com.pos.modelo.Conexion_Access;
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
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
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
        cargarLogo();
        lblFecha.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        aplicarPermisosPorRol();
        irInicio();
    }

    private void cargarLogo() {
        URL logoPersonalizado = getClass().getResource("/imagenes/logo.png");
        if (logoPersonalizado != null) {
            imgLogo.setImage(new Image(logoPersonalizado.toExternalForm()));
            return;
        }
        File logoGenerado = new File(InicializadorBD.RUTA_LOGO);
        if (logoGenerado.exists()) {
            imgLogo.setImage(new Image(logoGenerado.toURI().toString()));
        }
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
        lbl.setStyle("-fx-font-size: 15px; -fx-text-fill: #475569;");
        contenedorCentral.getChildren().setAll(lbl);
    }

    private double[] calcularResumenVentasHoy() {
        // [0] = ventas activas hoy, [1] = monto neto hoy, [2] = devuelto hoy, [3] = total historico
        double[] res = {0, 0, 0, 0};
        String hoyDMY = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String hoyYMD = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Set<Integer> ventasParcialesHoy = new HashSet<>();

        Conexion_Access conexionAccess = new Conexion_Access("", InicializadorBD.RUTA_BD, "", "");
        Connection conn = conexionAccess.getConexion();
        if (conn == null) {
            return res;
        }

        try (Statement st = conn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT id_venta, fecha, total, estado FROM Ventas")) {
                while (rs.next()) {
                    res[3]++;
                    String f = rs.getString("fecha") == null ? "" : rs.getString("fecha");
                    if (!f.contains(hoyDMY) && !f.contains(hoyYMD)) {
                        continue;
                    }

                    int idVenta = rs.getInt("id_venta");
                    double total = rs.getDouble("total");
                    String estado = rs.getString("estado") == null ? "" : rs.getString("estado").toUpperCase();

                    if (estado.contains("PARCIAL")) {
                        res[0]++;
                        res[1] += total;
                        ventasParcialesHoy.add(idVenta);
                    } else if (estado.contains("DEVUELT") || estado.contains("CANCEL")) {
                        res[2] += total;
                    } else {
                        res[0]++;
                        res[1] += total;
                    }
                }
            }

            if (!ventasParcialesHoy.isEmpty()) {
                try (ResultSet rsDev = st.executeQuery("SELECT id_venta, total_devuelto FROM Devoluciones")) {
                    while (rsDev.next()) {
                        if (ventasParcialesHoy.contains(rsDev.getInt("id_venta"))) {
                            double devueltoConIva = rsDev.getDouble("total_devuelto") * 1.16;
                            res[1] -= devueltoConIva;
                            res[2] += devueltoConIva;
                        }
                    }
                }
            }

            res[1] = Math.max(0.0, res[1]);
        } catch (SQLException e) {
            System.err.println("Error al calcular resumen de ventas: " + e.getMessage());
        } finally {
            conexionAccess.cerrarConexion();
        }
        return res;
    }

    @FXML
    public void irInicio() {
        lblTituloModulo.setText("Inicio");
        marcarActivo(btnInicio);

        int totalProductos = gestor.listar().size();
        int totalCategorias = gestor.listarCategorias().size();
        int stockBajo = gestor.listarProductosStockBajo().size();

        double[] resumen = calcularResumenVentasHoy();
        int ventasHoy = (int) resumen[0];
        double montoNetoHoy = resumen[1];
        double devueltoHoy = resumen[2];
        int totalHistorico = (int) resumen[3];

        String subVentas = devueltoHoy > 0
                ? String.format("Devoluciones hoy: -$%.2f | Historico: %d ventas", devueltoHoy, totalHistorico)
                : "Total historico registrado: " + totalHistorico + " ventas";

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(6));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(50);
        RowConstraints row2 = new RowConstraints();
        row2.setPercentHeight(50);
        grid.getRowConstraints().addAll(row1, row2);

        VBox cardProductos = crearTarjetaInicio(
                "Productos Activos",
                String.valueOf(totalProductos),
                "Articulos disponibles en catalogo",
                "#2563eb"
        );
        VBox cardStock = crearTarjetaInicio(
                "Stock",
                stockBajo == 0 ? "Saludable" : stockBajo + " alertas",
                stockBajo == 0 ? "Ningun producto por debajo del minimo" : "Productos requieren resurtido",
                stockBajo == 0 ? "#059669" : "#dc2626"
        );
        VBox cardCategorias = crearTarjetaInicio(
                "Categorias",
                String.valueOf(totalCategorias),
                "Departamentos activos en tienda",
                "#7c3aed"
        );
        VBox cardVentasDia = crearTarjetaInicio(
                "Ventas del dia",
                ventasHoy + "  ($" + String.format("%.2f", montoNetoHoy) + ")",
                subVentas,
                "#059669"
        );

        grid.add(cardProductos, 0, 0);
        grid.add(cardStock, 1, 0);
        grid.add(cardCategorias, 0, 1);
        grid.add(cardVentasDia, 1, 1);

        VBox.setVgrow(grid, Priority.ALWAYS);
        VBox contenedor = new VBox(grid);
        contenedor.setFillWidth(true);
        contenedorCentral.getChildren().setAll(contenedor);
    }

    private VBox crearTarjetaInicio(String titulo, String valor, String subtitulo, String colorAcento) {
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        Label lblValor = new Label(valor);
        lblValor.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: " + colorAcento + ";");

        Label lblSub = new Label(subtitulo);
        lblSub.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");
        lblSub.setWrapText(true);

        VBox card = new VBox(12, lblTitulo, lblValor, lblSub);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        card.getStyleClass().add("kpi-card");
        card.setStyle("-fx-border-color: " + colorAcento + " #e2e8f0 #e2e8f0 #e2e8f0; -fx-border-width: 4 1 1 1;");
        GridPane.setHgrow(card, Priority.ALWAYS);
        GridPane.setVgrow(card, Priority.ALWAYS);
        return card;
    }

    @FXML public void irVentas() { cargarVista("/vistas/VentasView.fxml", "Punto de Venta", btnVentas); }
    @FXML public void irProductos() { cargarVista("/vistas/ProductosView.fxml", "Gestion de Productos", btnProductos); }
    @FXML public void irInventario() { cargarVista("/vistas/InventarioView.fxml", "Control de Inventario", btnInventario); }
    @FXML public void irDevoluciones() { cargarVista("/vistas/DevolucionesView.fxml", "Devoluciones", btnDevoluciones); }
    @FXML public void irReportes() { cargarVista("/vistas/ReportesView.fxml", "Reportes JasperReports", btnReportes); }
    @FXML public void irIA() { cargarVista("/vistas/IAView.fxml", "Asistente IA", btnIA); }

    @FXML
    public void cerrarSesion() {
        Sesion.cerrar();
        MainApp.mostrarLogin();
    }
}