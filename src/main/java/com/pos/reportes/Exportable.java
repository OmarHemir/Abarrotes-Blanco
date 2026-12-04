package com.pos.reportes;

public interface Exportable {
    void mostrarVistaPrevia() throws Exception;
    String exportarPDF(String rutaDestino) throws Exception;
}