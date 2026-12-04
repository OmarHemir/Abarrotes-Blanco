package com.pos.controlador;

import java.io.File;
import java.util.List;

import com.pos.modelo.GestorPOS;
import com.pos.modelo.entidades.Categoria;
import com.pos.modelo.entidades.Producto;
import com.pos.modelo.entidades.Subcategoria;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

public class ProductosController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<Categoria> cmbFiltroCategoria;
    @FXML private CheckBox chkMostrarInactivos;

    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colCategoria;
    @FXML private TableColumn<Producto, Double> colPrecioVenta;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private Label lblContador;

    @FXML private Label lblModoFormulario;
    @FXML private ImageView imgProducto;
    @FXML private Label lblRutaCorta;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private ComboBox<Subcategoria> cmbSubcategoria;
    @FXML private TextField txtPrecioCompra;
    @FXML private TextField txtPrecioVenta;
    @FXML private TextField txtStock;
    @FXML private TextField txtStockMinimo;
    @FXML private Button btnBajaReactivar;

    private final GestorPOS gestor = GestorPOS.getInstancia();
    private final ObservableList<Producto> listaProductos = FXCollections.observableArrayList();
    private Producto productoSeleccionado;
    private String rutaImagenActual = "";

    @FXML
    public void initialize() {
        configurarTabla();
        cargarCategorias();
        configurarEventos();
        cargarTabla();
        nuevoProducto();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("nombreCategoria"));
        colPrecioVenta.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colEstado.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isActivo() ? "ACTIVO" : "INACTIVO"));

        tblProductos.setItems(listaProductos);
    }

    private void cargarCategorias() {
        List<Categoria> categorias = gestor.listarCategorias();

        ObservableList<Categoria> filtroList = FXCollections.observableArrayList();
        filtroList.add(new Categoria(0, "Todas las categorias", true));
        filtroList.addAll(categorias);
        cmbFiltroCategoria.setItems(filtroList);
        cmbFiltroCategoria.getSelectionModel().selectFirst();

        cmbCategoria.setItems(FXCollections.observableArrayList(categorias));
    }

    private void configurarEventos() {
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> cargarTabla());
        cmbFiltroCategoria.valueProperty().addListener((obs, oldVal, newVal) -> cargarTabla());
        chkMostrarInactivos.selectedProperty().addListener((obs, oldVal, newVal) -> cargarTabla());

        cmbCategoria.valueProperty().addListener((obs, oldVal, nuevaCat) -> {
            if (nuevaCat != null) {
                List<Subcategoria> subs = gestor.listarSubcategoriasPorCategoria(nuevaCat.getId());
                cmbSubcategoria.setItems(FXCollections.observableArrayList(subs));
                if (!subs.isEmpty()) {
                    cmbSubcategoria.getSelectionModel().selectFirst();
                }
            } else {
                cmbSubcategoria.getItems().clear();
            }
        });

        tblProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, nuevoSel) -> {
            if (nuevoSel != null) {
                cargarEnFormulario(nuevoSel);
            }
        });
    }

    private void cargarTabla() {
        String filtro = txtBuscar.getText();
        Categoria catFiltro = cmbFiltroCategoria.getValue();
        Integer idCat = (catFiltro != null && catFiltro.getId() > 0) ? catFiltro.getId() : null;
        boolean incluirInactivos = chkMostrarInactivos.isSelected();

        List<Producto> resultado = gestor.buscarProductos(filtro, idCat, incluirInactivos);
        listaProductos.setAll(resultado);
        lblContador.setText("Mostrando " + resultado.size() + " productos");
    }

    private void cargarEnFormulario(Producto p) {
        this.productoSeleccionado = p;
        lblModoFormulario.setText("Editando: " + p.getCodigo());

        txtCodigo.setText(p.getCodigo());
        txtNombre.setText(p.getNombre());
        txtPrecioCompra.setText(String.valueOf(p.getPrecioCompra()));
        txtPrecioVenta.setText(String.valueOf(p.getPrecioVenta()));
        txtStock.setText(String.valueOf(p.getStock()));
        txtStockMinimo.setText(String.valueOf(p.getStockMinimo()));

        for (Categoria c : cmbCategoria.getItems()) {
            if (c.getId() == p.getIdCategoria()) {
                cmbCategoria.setValue(c);
                break;
            }
        }
        for (Subcategoria s : cmbSubcategoria.getItems()) {
            if (s.getId() == p.getIdSubcategoria()) {
                cmbSubcategoria.setValue(s);
                break;
            }
        }

        rutaImagenActual = p.getRutaImagen() == null ? "" : p.getRutaImagen();
        mostrarImagen(rutaImagenActual);

        btnBajaReactivar.setDisable(false);
        if (p.isActivo()) {
            btnBajaReactivar.setText("Dar de baja logica");
            btnBajaReactivar.getStyleClass().removeAll("btn-primario", "btn-peligro");
            btnBajaReactivar.getStyleClass().add("btn-peligro");
        } else {
            btnBajaReactivar.setText("Reactivar producto");
            btnBajaReactivar.getStyleClass().removeAll("btn-primario", "btn-peligro");
            btnBajaReactivar.getStyleClass().add("btn-primario");
        }
    }

    private void mostrarImagen(String ruta) {
        if (ruta != null && !ruta.isBlank()) {
            File f = new File(ruta);
            if (f.exists()) {
                imgProducto.setImage(new Image(f.toURI().toString()));
                lblRutaCorta.setText(f.getName());
                return;
            }
        }
        imgProducto.setImage(null);
        lblRutaCorta.setText("Sin imagen");
    }

    @FXML
    public void limpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroCategoria.getSelectionModel().selectFirst();
        chkMostrarInactivos.setSelected(false);
        cargarTabla();
    }

    @FXML
    public void nuevoProducto() {
        productoSeleccionado = null;
        tblProductos.getSelectionModel().clearSelection();
        lblModoFormulario.setText("Nuevo Producto");

        txtCodigo.setText(gestor.generarSiguienteCodigo());
        txtNombre.clear();
        txtPrecioCompra.clear();
        txtPrecioVenta.clear();
        txtStock.setText("0");
        txtStockMinimo.setText("10");

        if (!cmbCategoria.getItems().isEmpty()) {
            cmbCategoria.getSelectionModel().selectFirst();
        }
        rutaImagenActual = "";
        mostrarImagen("");

        btnBajaReactivar.setDisable(true);
        btnBajaReactivar.setText("Dar de baja logica");
    }

    @FXML
    public void seleccionarImagen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar imagen del producto");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.jpeg"));
        File archivo = chooser.showOpenDialog(imgProducto.getScene().getWindow());
        if (archivo != null) {
            rutaImagenActual = archivo.getAbsolutePath();
            mostrarImagen(rutaImagenActual);
        }
    }

    @FXML
    public void guardarProducto() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();
        Categoria cat = cmbCategoria.getValue();
        Subcategoria sub = cmbSubcategoria.getValue();

        if (codigo.isEmpty() || nombre.isEmpty() || cat == null || sub == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos",
                    "Complete codigo, nombre, categoria y subcategoria.");
            return;
        }

        double precioCompra;
        double precioVenta;
        int stock;
        int stockMin;
        try {
            precioCompra = Double.parseDouble(txtPrecioCompra.getText().trim());
            precioVenta = Double.parseDouble(txtPrecioVenta.getText().trim());
            stock = Integer.parseInt(txtStock.getText().trim());
            stockMin = Integer.parseInt(txtStockMinimo.getText().trim());
            if (precioCompra < 0 || precioVenta < 0 || stock < 0 || stockMin < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Valores invalidos",
                    "Verifique que precios y existencias sean numeros validos y no negativos.");
            return;
        }

        boolean ok;
        if (productoSeleccionado == null) {
            Producto nuevo = new Producto(0, codigo, nombre, cat.getId(), sub.getId(),
                    precioCompra, precioVenta, stock, stockMin, rutaImagenActual, true);
            ok = gestor.agregar(nuevo);
        } else {
            productoSeleccionado.setCodigo(codigo);
            productoSeleccionado.setNombre(nombre);
            productoSeleccionado.setIdCategoria(cat.getId());
            productoSeleccionado.setIdSubcategoria(sub.getId());
            productoSeleccionado.setPrecioCompra(precioCompra);
            productoSeleccionado.setPrecioVenta(precioVenta);
            productoSeleccionado.setStock(stock);
            productoSeleccionado.setStockMinimo(stockMin);
            productoSeleccionado.setRutaImagen(rutaImagenActual);
            ok = gestor.actualizar(productoSeleccionado);
        }

        if (ok) {
            cargarTabla();
            nuevoProducto();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Operacion exitosa",
                    "El producto se guardo correctamente en la base de datos.");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar",
                    "No se pudo guardar el producto. Revise la consola.");
        }
    }

    @FXML
    public void cambiarEstadoProducto() {
        if (productoSeleccionado == null) {
            return;
        }
        if (productoSeleccionado.isActivo()) {
            gestor.eliminarLogico(productoSeleccionado.getId());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Baja logica",
                    "El producto fue desactivado correctamente.");
        } else {
            gestor.reactivarProducto(productoSeleccionado.getId());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Producto reactivado",
                    "El producto vuelve a estar activo en el catalogo.");
        }
        cargarTabla();
        nuevoProducto();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}