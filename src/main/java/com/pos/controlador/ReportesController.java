package com.pos.controlador;

import java.io.File;

import com.pos.reportes.ReporteGenerico;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.FileChooser;

public class ReportesController {

    @FXML private ListView<String> lstReportes;
    @FXML private Label lblEstado;

    @FXML
    public void initialize() {
        lstReportes.setItems(FXCollections.observableArrayList(
                "1. [Inventario] Catalogo General de Inventario",
                "2. [Inventario] Productos con Stock Bajo",
                "3. [Inventario] Movimientos de Inventario",
                "4. [Inventario] Valorizacion de Inventario",
                "5. [Ventas] Historial General de Ventas",
                "6. [Ventas] Detalle de Productos Vendidos",
                "7. [Ventas] Ventas con Descuento",
                "8. [Ventas] Productos Mas Vendidos",
                "9. [Devoluciones] Historial de Devoluciones",
                "10. [Devoluciones] Resumen de Devoluciones por Tipo",
                "11. [Ejecutivo] Resumen Ejecutivo General",
                "12. [Ejecutivo] Rentabilidad por Producto",
                "13. [Ejecutivo] Inventario por Categoria"
        ));
        lstReportes.getSelectionModel().selectFirst();
    }

    @FXML
    public void verVistaPrevia() {
        int indice = lstReportes.getSelectionModel().getSelectedIndex() + 1;
        if (indice <= 0) {
            return;
        }
        try {
            lblEstado.setText("Generando vista previa...");
            ReporteGenerico reporte = ReporteGenerico.crearPorIndice(indice);
            reporte.mostrarVistaPrevia();
            lblEstado.setText("Vista previa abierta.");
        } catch (Exception e) {
            lblEstado.setText("Error al generar reporte.");
            mostrarAlerta(Alert.AlertType.ERROR, "Error JasperReports", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void exportarPDF() {
        int indice = lstReportes.getSelectionModel().getSelectedIndex() + 1;
        if (indice <= 0) {
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar Reporte PDF");
        chooser.setInitialFileName("Reporte_" + indice + "_AbarrotesBlanco.pdf");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documento PDF", "*.pdf"));
        File destino = chooser.showSaveDialog(lstReportes.getScene().getWindow());
        if (destino == null) {
            return;
        }
        try {
            lblEstado.setText("Exportando PDF...");
            ReporteGenerico reporte = ReporteGenerico.crearPorIndice(indice);
            String ruta = reporte.exportarPDF(destino.getAbsolutePath());
            lblEstado.setText("PDF guardado correctamente.");
            mostrarAlerta(Alert.AlertType.INFORMATION, "Exportacion exitosa", "Reporte PDF guardado en:\n" + ruta);
        } catch (Exception e) {
            lblEstado.setText("Error al exportar PDF.");
            mostrarAlerta(Alert.AlertType.ERROR, "Error al exportar", e.getMessage());
            e.printStackTrace();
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