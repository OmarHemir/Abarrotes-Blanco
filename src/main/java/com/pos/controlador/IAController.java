package com.pos.controlador;

import com.pos.ia.AsistenteIA;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class IAController {

    @FXML private TextArea txtConversacion;
    @FXML private TextField txtPregunta;

    private final AsistenteIA asistente = new AsistenteIA();

    @FXML
    public void initialize() {
        txtConversacion.setText("Asistente IA de Abarrotes Blanco listo.\n"
                + "Use los botones superiores para analisis rapidos o escriba su consulta abajo.\n"
                + "--------------------------------------------------------------------\n\n");
    }

    @FXML
    public void enviarPregunta() {
        String pregunta = txtPregunta.getText().trim();
        if (pregunta.isEmpty()) {
            return;
        }
        String respuesta = asistente.responderConsulta(pregunta);
        agregarIntercambio("Usuario: " + pregunta, respuesta);
        txtPregunta.clear();
    }

    @FXML
    public void accionDiagnostico() {
        agregarIntercambio("Analisis solicitado: Diagnostico General", asistente.generarDiagnosticoGeneral());
    }

    @FXML
    public void accionResurtido() {
        agregarIntercambio("Analisis solicitado: Sugerencias de Resurtido", asistente.generarRecomendacionResurtido());
    }

    @FXML
    public void accionMasVendidos() {
        agregarIntercambio("Analisis solicitado: Productos Mas Vendidos", asistente.analizarProductosMasVendidos());
    }

    @FXML
    public void accionRentabilidad() {
        agregarIntercambio("Analisis solicitado: Rentabilidad por Producto", asistente.analizarRentabilidad());
    }

    @FXML
    public void limpiarHistorial() {
        initialize();
    }

    private void agregarIntercambio(String encabezado, String respuesta) {
        txtConversacion.appendText(encabezado + "\n\n" + respuesta + "\n");
        txtConversacion.appendText("--------------------------------------------------------------------\n\n");
    }
}