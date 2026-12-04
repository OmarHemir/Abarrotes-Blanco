package com.pos.reportes;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.pos.util.InicializadorBD;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

public abstract class ReporteBase implements Exportable {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    protected final String titulo;
    protected final String subtitulo;
    protected final String[] encabezados;

    public ReporteBase(String titulo, String subtitulo, String[] encabezados) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.encabezados = encabezados;
    }

    protected abstract List<FilaReporte> obtenerFilas();
    protected abstract String obtenerResumenPie(List<FilaReporte> filas);

    protected JasperPrint compilarYLlenar() throws Exception {
        InputStream plantilla = getClass().getResourceAsStream("/reportes/plantilla_reporte.jrxml");
        if (plantilla == null) {
            throw new IllegalStateException("No se encontro /reportes/plantilla_reporte.jrxml");
        }
        JasperReport reporte = JasperCompileManager.compileReport(plantilla);

        List<FilaReporte> filas = obtenerFilas();
        if (filas.isEmpty()) {
            filas.add(new FilaReporte("-", "Sin registros disponibles", "-", "-", "-"));
        }

        Map<String, Object> params = new HashMap<>();
        params.put("TITULO_REPORTE", titulo);
        params.put("SUBTITULO_REPORTE", subtitulo);
        params.put("FECHA_GENERACION", LocalDateTime.now().format(FORMATO));
        params.put("RUTA_LOGO", new File(InicializadorBD.RUTA_LOGO).getAbsolutePath());
        params.put("H1", encabezados[0]);
        params.put("H2", encabezados[1]);
        params.put("H3", encabezados[2]);
        params.put("H4", encabezados[3]);
        params.put("H5", encabezados[4]);
        params.put("RESUMEN_PIE", obtenerResumenPie(filas));

        JRBeanCollectionDataSource ds = new JRBeanCollectionDataSource(filas);
        return JasperFillManager.fillReport(reporte, params, ds);
    }

    @Override
    public void mostrarVistaPrevia() throws Exception {
        JasperPrint jp = compilarYLlenar();
        JasperViewer.viewReport(jp, false);
    }

    @Override
    public String exportarPDF(String rutaDestino) throws Exception {
        JasperPrint jp = compilarYLlenar();
        File archivo = new File(rutaDestino);
        if (archivo.getParentFile() != null && !archivo.getParentFile().exists()) {
            archivo.getParentFile().mkdirs();
        }
        JasperExportManager.exportReportToPdfFile(jp, archivo.getAbsolutePath());
        return archivo.getAbsolutePath();
    }
}