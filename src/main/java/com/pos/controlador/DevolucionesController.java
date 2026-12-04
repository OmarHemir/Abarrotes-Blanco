package com.pos.controlador;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pos.modelo.GestorPOS;
import com.pos.modelo.entidades.DetalleVenta;
import com.pos.modelo.entidades.Devolucion;
import com.pos.modelo.entidades.Venta;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class DevolucionesController {

    @FXML private TableView<Venta> tblVentas;
    @FXML private TableColumn<Venta, String> colVtaFolio;
    @FXML private TableColumn<Venta, String> colVtaFecha;
    @FXML private TableColumn<Venta, Double> colVtaTotal;
    @FXML private TableColumn<Venta, String> colVtaEstado;

    @FXML private TableView<DetalleVenta> tblDetalleVenta;
    @FXML private TableColumn<DetalleVenta, String> colDetCodigo;
    @FXML private TableColumn<DetalleVenta, String> colDetNombre;
    @FXML private TableColumn<DetalleVenta, Integer> colDetCantidad;
    @FXML private TableColumn<DetalleVenta, Double> colDetPrecio;
    @FXML private TableColumn<DetalleVenta, Double> colDetSubtotal;

    @FXML private Label lblFolioSeleccionado;
    @FXML private ComboBox<String> cmbTipoDevolucion;
    @FXML private TextField txtCantidadDevolver;
    @FXML private TextField txtMotivo;

    @FXML private TableView<Devolucion> tblDevoluciones;
    @FXML private TableColumn<Devolucion, String> colDevFolio;
    @FXML private TableColumn<Devolucion, String> colDevTipo;
    @FXML private TableColumn<Devolucion, Double> colDevTotal;
    @FXML private TableColumn<Devolucion, String> colDevMotivo;

    private final GestorPOS gestor = GestorPOS.getInstancia();
    private final ObservableList<Venta> listaVentas = FXCollections.observableArrayList();
    private final ObservableList<DetalleVenta> listaDetalle = FXCollections.observableArrayList();
    private final ObservableList<Devolucion> listaDevoluciones = FXCollections.observableArrayList();

    private Venta ventaSeleccionada;

    @FXML
    public void initialize() {
        cmbTipoDevolucion.setItems(FXCollections.observableArrayList("TOTAL", "PARCIAL"));
        cmbTipoDevolucion.getSelectionModel().selectFirst();
        txtCantidadDevolver.setDisable(true);

        configurarTablas();
        configurarEventos();
        recargarDatos();
    }

    private void configurarTablas() {
        colVtaFolio.setCellValueFactory(new PropertyValueFactory<>("folio"));
        colVtaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colVtaTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colVtaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        tblVentas.setItems(listaVentas);

        colDetCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoProducto"));
        colDetNombre.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colDetCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colDetPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colDetSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tblDetalleVenta.setItems(listaDetalle);

        colDevFolio.setCellValueFactory(new PropertyValueFactory<>("folioVenta"));
        colDevTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDevTotal.setCellValueFactory(new PropertyValueFactory<>("totalDevuelto"));
        colDevMotivo.setCellValueFactory(new PropertyValueFactory<>("motivo"));
        tblDevoluciones.setItems(listaDevoluciones);
    }

    private void configurarEventos() {
        tblVentas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, nuevaVenta) -> {
            ventaSeleccionada = nuevaVenta;
            if (nuevaVenta != null) {
                lblFolioSeleccionado.setText(nuevaVenta.getFolio());
                listaDetalle.setAll(gestor.listarDetalleVenta(nuevaVenta.getId()));
            } else {
                lblFolioSeleccionado.setText("Ninguna");
                listaDetalle.clear();
            }
        });

        cmbTipoDevolucion.valueProperty().addListener((obs, oldVal, nuevoTipo) -> {
            boolean esParcial = "PARCIAL".equals(nuevoTipo);
            txtCantidadDevolver.setDisable(!esParcial);
            if (!esParcial) {
                txtCantidadDevolver.clear();
            }
        });
    }

    private void recargarDatos() {
        listaVentas.setAll(gestor.listarVentas());
        listaDevoluciones.setAll(gestor.listarDevoluciones());
        listaDetalle.clear();
        ventaSeleccionada = null;
        lblFolioSeleccionado.setText("Ninguna");
    }

    @FXML
    public void procesarDevolucion() {
        if (ventaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione primero una venta de la tabla.");
            return;
        }
        if ("DEVUELTA_TOTAL".equalsIgnoreCase(ventaSeleccionada.getEstado())) {
            mostrarAlerta(Alert.AlertType.WARNING, "Venta ya devuelta", "Esta venta ya cuenta con una devolucion total.");
            return;
        }

        String tipo = cmbTipoDevolucion.getValue();
        String motivo = txtMotivo.getText().trim();
        if (motivo.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Motivo requerido", "Escriba el motivo de la devolucion.");
            return;
        }

        List<DetalleVenta> itemsADevolver = new ArrayList<>();
        if ("TOTAL".equals(tipo)) {
            itemsADevolver.addAll(listaDetalle);
        } else {
            DetalleVenta itemSel = tblDetalleVenta.getSelectionModel().getSelectedItem();
            if (itemSel == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Producto requerido",
                        "Para una devolucion PARCIAL seleccione el producto en la tabla de detalle.");
                return;
            }
            int cant;
            try {
                cant = Integer.parseInt(txtCantidadDevolver.getText().trim());
                if (cant <= 0 || cant > itemSel.getCantidad()) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Cantidad invalida",
                        "Ingrese una cantidad entre 1 y " + itemSel.getCantidad() + ".");
                return;
            }
            itemsADevolver.add(new DetalleVenta(
                    0, ventaSeleccionada.getId(), itemSel.getIdProducto(),
                    itemSel.getCodigoProducto(), itemSel.getNombreProducto(),
                    cant, itemSel.getPrecioUnitario()));
        }

        try {
            Devolucion dev = gestor.registrarDevolucion(ventaSeleccionada, tipo, motivo, itemsADevolver);
            txtMotivo.clear();
            txtCantidadDevolver.clear();
            recargarDatos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Devolucion registrada",
                    "Se registro la devolucion " + dev.getTipo() + " por $" + String.format("%.2f", dev.getTotalDevuelto())
                    + " y se reingreso el stock.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en BD", "No se pudo registrar la devolucion: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}