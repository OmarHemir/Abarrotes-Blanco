package com.pos.ia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.pos.modelo.GestorPOS;
import com.pos.modelo.entidades.DetalleVenta;
import com.pos.modelo.entidades.Devolucion;
import com.pos.modelo.entidades.Producto;
import com.pos.modelo.entidades.Venta;

public class AsistenteIA {

    private final GestorPOS gestor = GestorPOS.getInstancia();

    public String responderConsulta(String consulta) {
        if (consulta == null || consulta.trim().isEmpty()) {
            return "Escriba una consulta sobre inventario, ventas, resurtido o rentabilidad.";
        }

        String q = consulta.trim().toLowerCase();

        if (contieneAlguna(q, "resurt", "stock bajo", "agot", "alerta", "comprar", "reabast")) {
            return generarRecomendacionResurtido();
        }
        if (contieneAlguna(q, "mas vendido", "top", "popular", "demanda")) {
            return analizarProductosMasVendidos();
        }
        if (contieneAlguna(q, "venta", "ingreso", "ganancia", "vendido", "cuanto")) {
            return analizarVentasYBalance();
        }
        if (contieneAlguna(q, "rentab", "margen", "utilidad", "caro")) {
            return analizarRentabilidad();
        }
        if (contieneAlguna(q, "devolucion", "merma", "regreso")) {
            return analizarDevoluciones();
        }
        if (contieneAlguna(q, "resumen", "diagnostico", "estado", "general", "todo")) {
            return generarDiagnosticoGeneral();
        }

        String respuestaProducto = buscarProductoEnConsulta(q);
        if (respuestaProducto != null) {
            return respuestaProducto;
        }

        return "No identifique una instruccion especifica para: \"" + consulta + "\".\n"
                + "Pruebe preguntar sobre:\n"
                + "- Diagnostico general del negocio\n"
                + "- Que productos necesito resurtir\n"
                + "- Resumen de ventas e ingresos\n"
                + "- Productos mas vendidos\n"
                + "- Analisis de rentabilidad\n"
                + "- O escriba el nombre/codigo de un producto (ej. Coca-Cola o AB-0001).";
    }

    public String generarDiagnosticoGeneral() {
        List<Producto> productos = gestor.listar();
        List<Producto> stockBajo = gestor.listarProductosStockBajo();
        List<Venta> ventas = gestor.listarVentas();
        List<Devolucion> devoluciones = gestor.listarDevoluciones();

        double valorInventarioCosto = productos.stream()
                .mapToDouble(p -> p.getStock() * p.getPrecioCompra()).sum();
        double valorInventarioVenta = productos.stream()
                .mapToDouble(p -> p.getStock() * p.getPrecioVenta()).sum();
        double totalVentas = ventas.stream().mapToDouble(Venta::getTotal).sum();
        double totalDevuelto = devoluciones.stream().mapToDouble(Devolucion::getTotalDevuelto).sum();

        StringBuilder sb = new StringBuilder();
        sb.append("=== DIAGNOSTICO INTELIGENTE - ABARROTES BLANCO ===\n\n");
        sb.append("1. Catalogo e Inventario:\n");
        sb.append("   - Productos activos: ").append(productos.size()).append("\n");
        sb.append("   - Valor a costo: $").append(String.format("%.2f", valorInventarioCosto)).append("\n");
        sb.append("   - Valor a venta: $").append(String.format("%.2f", valorInventarioVenta)).append("\n");
        sb.append("   - Productos en alerta de stock bajo: ").append(stockBajo.size()).append("\n\n");

        sb.append("2. Desempeno Comercial:\n");
        sb.append("   - Ventas registradas: ").append(ventas.size()).append("\n");
        sb.append("   - Ingresos brutos: $").append(String.format("%.2f", totalVentas)).append("\n");
        sb.append("   - Devoluciones registradas: ").append(devoluciones.size())
          .append(" ($").append(String.format("%.2f", totalDevuelto)).append(")\n");
        sb.append("   - Ingreso neto: $").append(String.format("%.2f", totalVentas - totalDevuelto)).append("\n\n");

        sb.append("3. Recomendacion del Asistente:\n");
        if (!stockBajo.isEmpty()) {
            sb.append("   - Prioridad ALTA: Atender el resurtido de ")
              .append(stockBajo.size()).append(" productos por debajo del minimo.\n");
        } else {
            sb.append("   - Inventario saludable: Ningun producto esta por debajo del stock minimo.\n");
        }
        if (ventas.isEmpty()) {
            sb.append("   - Aun no hay ventas registradas para proyectar demanda historica.\n");
        }
        return sb.toString();
    }

    public String generarRecomendacionResurtido() {
        List<Producto> bajos = gestor.listarProductosStockBajo();
        if (bajos.isEmpty()) {
            return "No hay alertas de resurtido en este momento. Todos los productos activos tienen existencias por encima de su stock minimo.";
        }

        bajos.sort(Comparator.comparingInt(Producto::getStock));
        StringBuilder sb = new StringBuilder();
        sb.append("=== PLAN SUGERIDO DE RESURTIDO ===\n");
        sb.append("Se detectaron ").append(bajos.size()).append(" productos con stock critico:\n\n");

        double inversionEstimada = 0.0;
        int limite = Math.min(15, bajos.size());
        for (int i = 0; i < limite; i++) {
            Producto p = bajos.get(i);
            int sugerido = Math.max(10, (p.getStockMinimo() * 2) - p.getStock());
            double costoPedido = sugerido * p.getPrecioCompra();
            inversionEstimada += costoPedido;
            sb.append(String.format("- %s | %s | Stock: %d (Min: %d) -> Pedir: %d u. ($%.2f)\n",
                    p.getCodigo(), p.getNombre(), p.getStock(), p.getStockMinimo(), sugerido, costoPedido));
        }
        if (bajos.size() > limite) {
            sb.append("... y ").append(bajos.size() - limite).append(" productos mas.\n");
        }
        sb.append(String.format("\nInversion estimada para estos articulos: $%.2f", inversionEstimada));
        return sb.toString();
    }

    public String analizarVentasYBalance() {
        List<Venta> ventas = gestor.listarVentas();
        if (ventas.isEmpty()) {
            return "Aun no existen ventas registradas en el sistema. Registre ventas en el modulo Punto de Venta para generar metricas.";
        }

        double total = 0.0;
        double descuentos = 0.0;
        double impuestos = 0.0;
        for (Venta v : ventas) {
            total += v.getTotal();
            descuentos += v.getDescuento();
            impuestos += v.getImpuesto();
        }
        double ticketPromedio = total / ventas.size();

        return String.format(
                "=== ANALISIS DE VENTAS ===\n\n"
                + "- Total de ventas: %d\n"
                + "- Monto total cobrado: $%.2f\n"
                + "- Ticket promedio: $%.2f\n"
                + "- IVA recaudado: $%.2f\n"
                + "- Descuentos otorgados: $%.2f",
                ventas.size(), total, ticketPromedio, impuestos, descuentos);
    }

    public String analizarProductosMasVendidos() {
        List<Venta> ventas = gestor.listarVentas();
        if (ventas.isEmpty()) {
            return "Aun no hay historial de ventas para calcular los productos mas vendidos.";
        }

        Map<Integer, Integer> unidades = new HashMap<>();
        Map<Integer, Double> ingresos = new HashMap<>();
        for (Venta v : ventas) {
            for (DetalleVenta d : gestor.listarDetalleVenta(v.getId())) {
                unidades.merge(d.getIdProducto(), d.getCantidad(), Integer::sum);
                ingresos.merge(d.getIdProducto(), d.getSubtotal(), Double::sum);
            }
        }

        var ranking = new ArrayList<>(unidades.entrySet());
        ranking.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));

        StringBuilder sb = new StringBuilder("=== TOP PRODUCTOS MAS VENDIDOS ===\n\n");
        int limite = Math.min(10, ranking.size());
        for (int i = 0; i < limite; i++) {
            Map.Entry<Integer, Integer> entry = ranking.get(i);
            Producto p = gestor.buscarProductoPorId(entry.getKey());
            if (p != null) {
                sb.append(String.format("%d. %s - %s | %d unidades | Ingresos: $%.2f\n",
                        i + 1, p.getCodigo(), p.getNombre(), entry.getValue(),
                        ingresos.getOrDefault(entry.getKey(), 0.0)));
            }
        }
        return sb.toString();
    }

    public String analizarRentabilidad() {
        List<Producto> productos = gestor.listar();
        if (productos.isEmpty()) {
            return "No hay productos activos para analizar rentabilidad.";
        }

        productos.sort((a, b) -> Double.compare(
                (b.getPrecioVenta() - b.getPrecioCompra()),
                (a.getPrecioVenta() - a.getPrecioCompra())));

        StringBuilder sb = new StringBuilder("=== TOP 10 PRODUCTOS CON MAYOR MARGEN UNITARIO ===\n\n");
        int limite = Math.min(10, productos.size());
        for (int i = 0; i < limite; i++) {
            Producto p = productos.get(i);
            double margen = p.getPrecioVenta() - p.getPrecioCompra();
            double porcentaje = p.getPrecioCompra() > 0 ? (margen / p.getPrecioCompra()) * 100.0 : 0.0;
            sb.append(String.format("%d. %s - %s | Compra: $%.2f | Venta: $%.2f | Ganancia: $%.2f (%.1f%%)\n",
                    i + 1, p.getCodigo(), p.getNombre(), p.getPrecioCompra(), p.getPrecioVenta(), margen, porcentaje));
        }
        return sb.toString();
    }

    public String analizarDevoluciones() {
        List<Devolucion> devs = gestor.listarDevoluciones();
        if (devs.isEmpty()) {
            return "No hay devoluciones registradas. La tasa de devolucion actual es de 0%.";
        }
        double monto = devs.stream().mapToDouble(Devolucion::getTotalDevuelto).sum();
        return String.format(
                "=== ANALISIS DE DEVOLUCIONES ===\n\n"
                + "- Total de devoluciones: %d\n"
                + "- Monto total devuelto: $%.2f\n"
                + "- Ultimo motivo registrado: %s",
                devs.size(), monto, devs.get(0).getMotivo());
    }

    private String buscarProductoEnConsulta(String consulta) {
        List<Producto> encontrados = gestor.buscarProductos(consulta, null, false);
        if (encontrados.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder("Coincidencias encontradas en el catalogo:\n\n");
        int limite = Math.min(5, encontrados.size());
        for (int i = 0; i < limite; i++) {
            Producto p = encontrados.get(i);
            sb.append(String.format("- %s | %s | Precio: $%.2f | Stock: %d (%s)\n",
                    p.getCodigo(), p.getNombre(), p.getPrecioVenta(), p.getStock(), p.getEstadoStock()));
        }
        return sb.toString();
    }

    private boolean contieneAlguna(String texto, String... palabras) {
        for (String p : palabras) {
            if (texto.contains(p)) {
                return true;
            }
        }
        return false;
    }
}