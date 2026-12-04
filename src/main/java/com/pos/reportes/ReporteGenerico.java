package com.pos.reportes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.pos.modelo.GestorPOS;
import com.pos.modelo.entidades.DetalleVenta;
import com.pos.modelo.entidades.Devolucion;
import com.pos.modelo.entidades.MovimientoInventario;
import com.pos.modelo.entidades.Producto;
import com.pos.modelo.entidades.Venta;

public class ReporteGenerico extends ReporteBase {

    private final int tipoReporte;
    private final GestorPOS gestor = GestorPOS.getInstancia();

    public ReporteGenerico(int tipoReporte, String titulo, String subtitulo, String[] encabezados) {
        super(titulo, subtitulo, encabezados);
        this.tipoReporte = tipoReporte;
    }

    public static ReporteGenerico crearPorIndice(int indice) {
        return switch (indice) {
            case 1 -> new ReporteGenerico(1, "1. Catalogo General de Inventario", "Inventario - Abarrotes Blanco",
                    new String[]{"Codigo", "Producto", "Categoria", "Stock", "P. Venta"});
            case 2 -> new ReporteGenerico(2, "2. Productos con Stock Bajo", "Inventario - Alertas de Reabastecimiento",
                    new String[]{"Codigo", "Producto", "Categoria", "Stock", "Minimo"});
            case 3 -> new ReporteGenerico(3, "3. Movimientos de Inventario", "Inventario - Entradas, Salidas y Ajustes",
                    new String[]{"Fecha", "Producto", "Tipo", "Cantidad", "Motivo"});
            case 4 -> new ReporteGenerico(4, "4. Valorizacion de Inventario", "Inventario - Costo vs Venta",
                    new String[]{"Codigo", "Producto", "Stock", "Valor Costo", "Valor Venta"});
            case 5 -> new ReporteGenerico(5, "5. Historial General de Ventas", "Ventas - Abarrotes Blanco",
                    new String[]{"Folio", "Fecha", "Estado", "IVA", "Total"});
            case 6 -> new ReporteGenerico(6, "6. Detalle de Productos Vendidos", "Ventas - Desglose por Articulo",
                    new String[]{"Codigo", "Producto", "Cant. Vendida", "P. Unit", "Subtotal"});
            case 7 -> new ReporteGenerico(7, "7. Ventas con Descuento", "Ventas - Descuentos Aplicados",
                    new String[]{"Folio", "Fecha", "Subtotal", "Descuento", "Total"});
            case 8 -> new ReporteGenerico(8, "8. Productos Mas Vendidos", "Ventas - Ranking Top",
                    new String[]{"Codigo", "Producto", "Categoria", "Unidades", "Ingresos"});
            case 9 -> new ReporteGenerico(9, "9. Historial de Devoluciones", "Devoluciones - Total y Parcial",
                    new String[]{"Folio Venta", "Motivo", "Fecha", "Tipo", "Devuelto"});
            case 10 -> new ReporteGenerico(10, "10. Resumen de Devoluciones por Tipo", "Devoluciones - Analisis",
                    new String[]{"Tipo", "Descripcion", "Cantidad", "Porcentaje", "Monto"});
            case 11 -> new ReporteGenerico(11, "11. Resumen Ejecutivo General", "Ejecutivo - Indicadores Clave",
                    new String[]{"Area", "Indicador", "Detalle", "Cantidad", "Monto"});
            case 12 -> new ReporteGenerico(12, "12. Rentabilidad por Producto", "Ejecutivo - Margen de Ganancia",
                    new String[]{"Codigo", "Producto", "P. Compra", "P. Venta", "Margen"});
            default -> new ReporteGenerico(13, "13. Inventario por Categoria", "Ejecutivo - Distribucion del Catalogo",
                    new String[]{"ID", "Categoria", "Productos", "Unidades", "Valor Venta"});
        };
    }

    @Override
    protected List<FilaReporte> obtenerFilas() {
        List<FilaReporte> filas = new ArrayList<>();
        switch (tipoReporte) {
            case 1 -> {
                for (Producto p : gestor.listar()) {
                    filas.add(new FilaReporte(p.getCodigo(), p.getNombre(), p.getNombreCategoria(),
                            String.valueOf(p.getStock()), String.format("$%.2f", p.getPrecioVenta())));
                }
            }
            case 2 -> {
                for (Producto p : gestor.listarProductosStockBajo()) {
                    filas.add(new FilaReporte(p.getCodigo(), p.getNombre(), p.getNombreCategoria(),
                            String.valueOf(p.getStock()), String.valueOf(p.getStockMinimo())));
                }
            }
            case 3 -> {
                for (MovimientoInventario m : gestor.listarMovimientos()) {
                    filas.add(new FilaReporte(m.getFecha(), m.getNombreProducto(), m.getTipo(),
                            String.valueOf(m.getCantidad()), m.getMotivo()));
                }
            }
            case 4 -> {
                for (Producto p : gestor.listar()) {
                    double vCosto = p.getStock() * p.getPrecioCompra();
                    double vVenta = p.getStock() * p.getPrecioVenta();
                    filas.add(new FilaReporte(p.getCodigo(), p.getNombre(), String.valueOf(p.getStock()),
                            String.format("$%.2f", vCosto), String.format("$%.2f", vVenta)));
                }
            }
            case 5 -> {
                for (Venta v : gestor.listarVentas()) {
                    filas.add(new FilaReporte(v.getFolio(), v.getFecha(), v.getEstado(),
                            String.format("$%.2f", v.getImpuesto()), String.format("$%.2f", v.getTotal())));
                }
            }
            case 6 -> {
                for (Venta v : gestor.listarVentas()) {
                    for (DetalleVenta d : gestor.listarDetalleVenta(v.getId())) {
                        filas.add(new FilaReporte(d.getCodigoProducto(), d.getNombreProducto(),
                                String.valueOf(d.getCantidad()), String.format("$%.2f", d.getPrecioUnitario()),
                                String.format("$%.2f", d.getSubtotal())));
                    }
                }
            }
            case 7 -> {
                for (Venta v : gestor.listarVentas()) {
                    if (v.getDescuento() > 0) {
                        filas.add(new FilaReporte(v.getFolio(), v.getFecha(), String.format("$%.2f", v.getSubtotal()),
                                String.format("$%.2f", v.getDescuento()), String.format("$%.2f", v.getTotal())));
                    }
                }
            }
            case 8 -> {
                Map<Integer, Integer> unidades = new HashMap<>();
                Map<Integer, Double> ingresos = new HashMap<>();
                for (Venta v : gestor.listarVentas()) {
                    for (DetalleVenta d : gestor.listarDetalleVenta(v.getId())) {
                        unidades.merge(d.getIdProducto(), d.getCantidad(), Integer::sum);
                        ingresos.merge(d.getIdProducto(), d.getSubtotal(), Double::sum);
                    }
                }
                var orden = new ArrayList<>(unidades.entrySet());
                orden.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
                for (Map.Entry<Integer, Integer> e : orden) {
                    Producto p = gestor.buscarProductoPorId(e.getKey());
                    if (p != null) {
                        filas.add(new FilaReporte(p.getCodigo(), p.getNombre(), p.getNombreCategoria(),
                                String.valueOf(e.getValue()), String.format("$%.2f", ingresos.getOrDefault(e.getKey(), 0.0))));
                    }
                }
            }
            case 9 -> {
                for (Devolucion d : gestor.listarDevoluciones()) {
                    filas.add(new FilaReporte(d.getFolioVenta(), d.getMotivo(), d.getFecha(),
                            d.getTipo(), String.format("$%.2f", d.getTotalDevuelto())));
                }
            }
            case 10 -> {
                List<Devolucion> devs = gestor.listarDevoluciones();
                int totCount = 0, parCount = 0;
                double totMonto = 0, parMonto = 0;
                for (Devolucion d : devs) {
                    if ("TOTAL".equalsIgnoreCase(d.getTipo())) {
                        totCount++;
                        totMonto += d.getTotalDevuelto();
                    } else {
                        parCount++;
                        parMonto += d.getTotalDevuelto();
                    }
                }
                int totalReg = Math.max(1, devs.size());
                filas.add(new FilaReporte("TOTAL", "Devoluciones completas", String.valueOf(totCount),
                        String.format("%.1f%%", (totCount * 100.0) / totalReg), String.format("$%.2f", totMonto)));
                filas.add(new FilaReporte("PARCIAL", "Devoluciones parciales", String.valueOf(parCount),
                        String.format("%.1f%%", (parCount * 100.0) / totalReg), String.format("$%.2f", parMonto)));
            }
            case 11 -> {
                List<Producto> prods = gestor.listar();
                List<Venta> ventas = gestor.listarVentas();
                List<Devolucion> devs = gestor.listarDevoluciones();
                double valorInv = prods.stream().mapToDouble(p -> p.getStock() * p.getPrecioVenta()).sum();
                double totalVtas = ventas.stream().mapToDouble(Venta::getTotal).sum();
                double totalDevs = devs.stream().mapToDouble(Devolucion::getTotalDevuelto).sum();
                filas.add(new FilaReporte("Catalogo", "Productos activos", "Inventario disponible", String.valueOf(prods.size()), String.format("$%.2f", valorInv)));
                filas.add(new FilaReporte("Alertas", "Stock bajo", "Por debajo del minimo", String.valueOf(gestor.listarProductosStockBajo().size()), "-"));
                filas.add(new FilaReporte("Ventas", "Ventas registradas", "Ingresos brutos", String.valueOf(ventas.size()), String.format("$%.2f", totalVtas)));
                filas.add(new FilaReporte("Devoluciones", "Devoluciones", "Monto devuelto", String.valueOf(devs.size()), String.format("$%.2f", totalDevs)));
                filas.add(new FilaReporte("Balance", "Ingreso neto", "Ventas menos devoluciones", "-", String.format("$%.2f", totalVtas - totalDevs)));
            }
            case 12 -> {
                for (Producto p : gestor.listar()) {
                    double margen = p.getPrecioVenta() - p.getPrecioCompra();
                    filas.add(new FilaReporte(p.getCodigo(), p.getNombre(), String.format("$%.2f", p.getPrecioCompra()),
                            String.format("$%.2f", p.getPrecioVenta()), String.format("$%.2f", margen)));
                }
            }
            default -> {
                Map<String, Integer> prodsCat = new HashMap<>();
                Map<String, Integer> unidCat = new HashMap<>();
                Map<String, Double> valCat = new HashMap<>();
                for (Producto p : gestor.listar()) {
                    String cat = p.getNombreCategoria();
                    prodsCat.merge(cat, 1, Integer::sum);
                    unidCat.merge(cat, p.getStock(), Integer::sum);
                    valCat.merge(cat, p.getStock() * p.getPrecioVenta(), Double::sum);
                }
                int idx = 1;
                for (String cat : prodsCat.keySet()) {
                    filas.add(new FilaReporte(String.valueOf(idx++), cat, String.valueOf(prodsCat.get(cat)),
                            String.valueOf(unidCat.get(cat)), String.format("$%.2f", valCat.get(cat))));
                }
            }
        }
        return filas;
    }

    @Override
    protected String obtenerResumenPie(List<FilaReporte> filas) {
        return "Abarrotes Blanco POS | Total de registros en reporte: " + filas.size();
    }
}