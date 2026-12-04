package com.pos.controlador;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.pos.modelo.GestorPOS;
import com.pos.modelo.entidades.DetalleVenta;
import com.pos.modelo.entidades.Producto;
import com.pos.modelo.entidades.Venta;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Font;

public class VentasController {

    private static final double TASA_IVA = 0.16;
    private static final String RUTA_TICKETS = "reportes";

    @FXML private TextField txtBuscarProducto;
    @FXML private TextField txtCantidad;

    @FXML private TableView<Producto> tblCatalogo;
    @FXML private TableColumn<Producto, String> colCatCodigo;
    @FXML private TableColumn<Producto, String> colCatNombre;
    @FXML private TableColumn<Producto, Double> colCatPrecio;
    @FXML private TableColumn<Producto, Integer> colCatStock;

    @FXML private TableView<DetalleVenta> tblCarrito;
    @FXML private TableColumn<DetalleVenta, String> colCarCodigo;
    @FXML private TableColumn<DetalleVenta, String> colCarNombre;
    @FXML private TableColumn<DetalleVenta, Integer> colCarCantidad;
    @FXML private TableColumn<DetalleVenta, Double> colCarPrecio;
    @FXML private TableColumn<DetalleVenta, Double> colCarSubtotal;

    @FXML private Label lblSubtotal;
    @FXML private TextField txtDescuento;
    @FXML private Label lblImpuesto;
    @FXML private Label lblTotal;
    @FXML private TextField txtPagoCon;
    @FXML private Label lblCambio;

    private final GestorPOS gestor = GestorPOS.getInstancia();
    private final ObservableList<Producto> listaCatalogo = FXCollections.observableArrayList();
    private final ObservableList<DetalleVenta> listaCarrito = FXCollections.observableArrayList();

    private double totalActual = 0.0;
    private int contadorTemporal = 1;

    @FXML
    public void initialize() {
        configurarTablas();
        configurarEventos();
        cargarCatalogo();
        recalcularTotales();
    }

    private void configurarTablas() {
        colCatCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colCatNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCatPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colCatStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        tblCatalogo.setItems(listaCatalogo);

        colCarCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoProducto"));
        colCarNombre.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCarCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colCarPrecio.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colCarSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tblCarrito.setItems(listaCarrito);

        tblCatalogo.setRowFactory(tv -> {
            TableRow<Producto> fila = new TableRow<>();
            fila.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !fila.isEmpty()) {
                    agregarProducto(fila.getItem());
                }
            });
            return fila;
        });
    }

    private void configurarEventos() {
        txtBuscarProducto.textProperty().addListener((obs, oldVal, newVal) -> cargarCatalogo());
        txtBuscarProducto.setOnAction(e -> {
            Producto porCodigo = gestor.buscarProductoPorCodigo(txtBuscarProducto.getText().trim());
            if (porCodigo != null) {
                agregarProducto(porCodigo);
                txtBuscarProducto.clear();
            } else if (!listaCatalogo.isEmpty()) {
                agregarProducto(listaCatalogo.get(0));
            }
        });

        txtDescuento.textProperty().addListener((obs, oldVal, newVal) -> recalcularTotales());
        txtPagoCon.textProperty().addListener((obs, oldVal, newVal) -> recalcularCambio());
    }

    private void cargarCatalogo() {
        List<Producto> encontrados = gestor.buscarProductos(txtBuscarProducto.getText(), null, false);
        listaCatalogo.setAll(encontrados);
    }

    @FXML
    public void agregarSeleccionadoAlCarrito() {
        Producto seleccionado = tblCatalogo.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Producto porCodigo = gestor.buscarProductoPorCodigo(txtBuscarProducto.getText().trim());
            if (porCodigo != null) {
                seleccionado = porCodigo;
            }
        }
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin seleccion", "Seleccione un producto de la tabla o escriba su codigo.");
            return;
        }
        agregarProducto(seleccionado);
    }

    private void agregarProducto(Producto prod) {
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

        if (prod.getStock() <= 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin existencias", "El producto " + prod.getNombre() + " no tiene stock disponible.");
            return;
        }

        for (DetalleVenta item : listaCarrito) {
            if (item.getIdProducto() == prod.getId()) {
                int nuevaCant = item.getCantidad() + cantidad;
                if (nuevaCant > prod.getStock()) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente",
                            "Solo hay " + prod.getStock() + " unidades disponibles de " + prod.getNombre() + ".");
                    return;
                }
                item.setCantidad(nuevaCant);
                tblCarrito.refresh();
                txtCantidad.setText("1");
                recalcularTotales();
                return;
            }
        }

        if (cantidad > prod.getStock()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Stock insuficiente",
                    "Solo hay " + prod.getStock() + " unidades disponibles de " + prod.getNombre() + ".");
            return;
        }

        DetalleVenta nuevo = new DetalleVenta(contadorTemporal++, 0, prod.getId(), prod.getCodigo(), prod.getNombre(), cantidad, prod.getPrecioVenta());
        listaCarrito.add(nuevo);
        tblCarrito.refresh();
        txtCantidad.setText("1");
        recalcularTotales();
    }

    @FXML
    public void quitarDelCarrito() {
        int indice = tblCarrito.getSelectionModel().getSelectedIndex();
        if (indice >= 0 && indice < listaCarrito.size()) {
            listaCarrito.remove(indice);
            tblCarrito.getSelectionModel().clearSelection();
            tblCarrito.refresh();
            recalcularTotales();
        }
    }

    @FXML
    public void vaciarCarrito() {
        listaCarrito.clear();
        tblCarrito.getSelectionModel().clearSelection();
        tblCarrito.refresh();
        txtDescuento.setText("0.00");
        txtPagoCon.clear();
        recalcularTotales();
    }

    private void recalcularTotales() {
        double subtotal = 0.0;
        for (DetalleVenta item : listaCarrito) {
            subtotal += item.getCantidad() * item.getPrecioUnitario();
        }
        subtotal = redondear(subtotal);

        double descuento = leerDoubleSeguro(txtDescuento.getText());
        if (descuento < 0) {
            descuento = 0;
        }
        if (descuento > subtotal) {
            descuento = subtotal;
        }

        double base = subtotal - descuento;
        double impuesto = redondear(base * TASA_IVA);
        totalActual = redondear(base + impuesto);

        lblSubtotal.setText(String.format("$%.2f", subtotal));
        lblImpuesto.setText(String.format("$%.2f", impuesto));
        lblTotal.setText(String.format("$%.2f", totalActual));

        recalcularCambio();
    }

    private void recalcularCambio() {
        double pago = leerDoubleSeguro(txtPagoCon.getText());
        if (pago <= 0 || pago < totalActual) {
            lblCambio.setText("$0.00");
        } else {
            double cambio = redondear(pago - totalActual);
            lblCambio.setText(String.format("$%.2f", cambio));
        }
    }

    @FXML
    public void cobrarVenta() {
        if (listaCarrito.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Carrito vacio", "Agregue al menos un producto para registrar la venta.");
            return;
        }

        double descuento = leerDoubleSeguro(txtDescuento.getText());
        double pago = leerDoubleSeguro(txtPagoCon.getText());
        if (pago > 0 && pago < totalActual) {
            mostrarAlerta(Alert.AlertType.WARNING, "Pago insuficiente",
                    String.format("El monto recibido ($%.2f) es menor al total ($%.2f).", pago, totalActual));
            return;
        }

        List<DetalleVenta> copiaCarrito = new ArrayList<>(listaCarrito);
        try {
            Venta venta = gestor.registrarVenta(copiaCarrito, descuento);
            double efectivo = pago > 0 ? pago : venta.getTotal();
            double cambio = redondear(Math.max(0.0, efectivo - venta.getTotal()));

            String textoTicket = construirTicket(venta, copiaCarrito, efectivo, cambio);
            String archivoTicket = guardarTicketArchivo(venta.getFolio(), textoTicket);

            vaciarCarrito();
            cargarCatalogo();
            mostrarTicketDialog(venta.getFolio(), textoTicket, archivoTicket);
        } catch (IllegalStateException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validacion", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error en BD", "No se pudo registrar la venta: " + e.getMessage());
        }
    }

    private String construirTicket(Venta v, List<DetalleVenta> items, double pago, double cambio) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("            ABARROTES BLANCO            \n");
        sb.append("       Ticket de Compra / Venta         \n");
        sb.append("========================================\n");
        sb.append("Folio : ").append(v.getFolio()).append("\n");
        sb.append("Fecha : ").append(v.getFecha()).append("\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-4s %-20s %14s\n", "Cant", "Producto", "Importe"));
        sb.append("----------------------------------------\n");
        for (DetalleVenta d : items) {
            String nom = d.getNombreProducto().length() > 20
                    ? d.getNombreProducto().substring(0, 20)
                    : d.getNombreProducto();
            sb.append(String.format("%-4d %-20s $%13.2f\n", d.getCantidad(), nom, d.getSubtotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-25s $%13.2f\n", "Subtotal:", v.getSubtotal()));
        sb.append(String.format("%-25s $%13.2f\n", "Descuento:", v.getDescuento()));
        sb.append(String.format("%-25s $%13.2f\n", "IVA (16%):", v.getImpuesto()));
        sb.append(String.format("%-25s $%13.2f\n", "TOTAL:", v.getTotal()));
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-25s $%13.2f\n", "Efectivo recibido:", pago));
        sb.append(String.format("%-25s $%13.2f\n", "Cambio:", cambio));
        sb.append("========================================\n");
        sb.append("      Gracias por su preferencia!       \n");
        sb.append("========================================\n");
        return sb.toString();
    }

    private String guardarTicketArchivo(String folio, String contenido) {
        File dir = new File(RUTA_TICKETS);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File archivo = new File(dir, "TICKET_" + folio + ".pdf");
        Document documento = new Document(PageSize.A6, 20, 20, 20, 20);
        try {
            PdfWriter.getInstance(documento, new FileOutputStream(archivo));
            documento.open();
            com.lowagie.text.Font fuenteTicket = FontFactory.getFont(FontFactory.COURIER, 8);
            documento.add(new Paragraph(contenido, fuenteTicket));
            documento.close();
            return archivo.getPath();
        } catch (Exception e) {
            System.err.println("No se pudo guardar ticket PDF: " + e.getMessage());
            return "";
        }
    }

    private void mostrarTicketDialog(String folio, String ticket, String rutaArchivo) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Venta Registrada - " + folio);
        alerta.setHeaderText(rutaArchivo.isEmpty() ? "Ticket generado" : "Ticket PDF guardado en: " + rutaArchivo);

        TextArea area = new TextArea(ticket);
        area.setEditable(false);
        area.setFont(Font.font("Monospaced", 12));
        area.setPrefSize(400, 360);

        alerta.getDialogPane().setContent(area);
        alerta.showAndWait();
    }

    private double leerDoubleSeguro(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}