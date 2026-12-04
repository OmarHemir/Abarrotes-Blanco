package com.pos.controlador;

import java.util.List;
import java.util.stream.Collectors;

import com.pos.modelo.GestorPOS;
import com.pos.modelo.entidades.MovimientoInventario;
import com.pos.modelo.entidades.Producto;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class InventarioController {

    @FXML private ComboBox<Producto> cmbProducto;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtMotivo;

    @FXML private TextField txtBuscar;
    @FXML private CheckBox chkSoloStockBajo;
    @FXML private Label lblResumenStock;

    @FXML private TableView<Producto> tblExistencias;
    @FXML private TableColumn<Producto, String> colExCodigo;
    @FXML private TableColumn<Producto, String> colExNombre;
    @FXML private TableColumn<Producto, String> colExCategoria;
    @FXML private TableColumn<Producto, Integer> colExStock;
    @FXML private TableColumn<Producto, Integer> colExMinimo;
    @FXML private TableColumn<Producto, String> colExEstado;

    @FXML private TableView<MovimientoInventario> tblMovimientos;
    @FXML private TableColumn<MovimientoInventario, String> colMovFecha;
    @FXML private TableColumn<MovimientoInventario, String> colMovCodigo;
    @FXML private TableColumn<MovimientoInventario, String> colMovProducto;
    @FXML private TableColumn<MovimientoInventario, String> colMovTipo;
    @FXML private TableColumn<MovimientoInventario, Integer> colMovCantidad;
    @FXML private TableColumn<MovimientoInventario, String> colMovMotivo;

    private final GestorPOS gestor = GestorPOS.getInstancia();
    private final ObservableList<Producto> listaExistencias = FXCollections.observableArrayList();
    private final ObservableList<MovimientoInventario> listaMovimientos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("ENTRADA", "SALIDA", "AJUSTE"));
        cmbTipo.getSelectionModel().selectFirst();

        configurarTablas();
        configurarEventos();
        recargarTodo();
    }

    private void configurarTablas() {
        colExCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colExNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colExCategoria.setCellValueFactory(new PropertyValueFactory<>("nombreCategoria"));
        colExStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colExMinimo.setCellValueFactory(new PropertyValueFactory<>("stockMinimo"));
        colExEstado.setCellValueFactory(new PropertyValueFactory<>("estadoStock"));
        tblExistencias.setItems(listaExistencias);

        colMovFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colMovCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoProducto"));
        colMovProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colMovTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colMovCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colMovMotivo.setCellValueFactory(new PropertyValueFactory<>("motivo"));
        tblMovimientos.setItems(listaMovimientos);
    }

    private void configurarEventos() {
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> cargarExistencias());
        chkSoloStockBajo.selectedProperty().addListener((obs, oldVal, newVal) -> cargarExistencias());

        tblExistencias.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, nuevoSel) -> {
            if (nuevoSel != null) {
                cmbProducto.setValue(nuevoSel);
            }
        });
    }

    private void recargarTodo() {
        List<Producto> todos = gestor.listar();
        cmbProducto.setItems(FXCollections.observableArrayList(todos));
        cargarExistencias();
        cargarMovimientos();
    }

    private void cargarExistencias() {
        List<Producto> filtrados = gestor.buscarProductos(txtBuscar.getText(), null, false);
        if (chkSoloStockBajo.isSelected()) {
            filtrados = filtrados.stream()
                    .filter(Producto::isStockBajo)
                    .collect(Collectors.toList());
        }
        listaExistencias.setAll(filtrados);

        long bajos = gestor.listarProductosStockBajo().size();
        lblResumenStock.setText("Mostrando: " + filtrados.size() + " | Alertas stock bajo: " + bajos);
    }

    private void cargarMovimientos() {
        listaMovimientos.setAll(gestor.listarMovimientos());
    }

    @FXML
    public void registrarMovimiento() {
        Producto producto = cmbProducto.getValue();
        String tipo = cmbTipo.getValue();
        String motivo = txtMotivo.getText().trim();

        if (producto == null || tipo == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos", "Seleccione un producto y un tipo de movimiento.");
            return;
        }
        if (motivo.isEmpty()) {
            motivo = "Movimiento manual (" + tipo + ")";
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cantidad invalida", "Ingrese una cantidad entera mayor a 0.");
            return;
        }

        boolean ok = gestor.registrarMovimientoInventario(producto.getId(), tipo, cantidad, motivo);
        if (ok) {
            txtCantidad.clear();
            txtMotivo.clear();
            recargarTodo();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Movimiento aplicado",
                    "Se registro el movimiento de " + tipo + " correctamente.");
        } else {
            mostrarAlerta(Alert.AlertType.WARNING, "No se pudo aplicar",
                    "Verifique que el producto tenga stock suficiente si esta registrando una SALIDA.");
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