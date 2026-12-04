package com.pos.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.pos.modelo.entidades.Categoria;
import com.pos.modelo.entidades.DetalleVenta;
import com.pos.modelo.entidades.Devolucion;
import com.pos.modelo.entidades.MovimientoInventario;
import com.pos.modelo.entidades.Producto;
import com.pos.modelo.entidades.Subcategoria;
import com.pos.modelo.entidades.Venta;
import com.pos.util.InicializadorBD;

public class GestorPOS implements Gestionable<Producto> {

    private static GestorPOS instancia;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final double TASA_IVA = 0.16;

    private final Conexion_Access conexionAccess;
    private final BaseDatos baseDatos;

    private GestorPOS() {
        this.conexionAccess = new Conexion_Access("", InicializadorBD.RUTA_BD, "", "");
        this.baseDatos = new BaseDatos(conexionAccess.getConexion());
    }

    public static synchronized GestorPOS getInstancia() {
        if (instancia == null) {
            instancia = new GestorPOS();
        }
        return instancia;
    }

    public Connection getConexion() {
        return conexionAccess.getConexion();
    }

    public BaseDatos getBaseDatos() {
        return baseDatos;
    }

    public void cerrar() {
        conexionAccess.cerrarConexion();
        instancia = null;
    }

    // ==================== CATEGORIAS Y SUBCATEGORIAS ====================

    public List<Categoria> listarCategorias() {
        List<Categoria> lista = new ArrayList<>();
        ArrayList<String[]> filas = baseDatos.consultar("Categorias", "id_categoria, nombre, activo", "activo = 1 ORDER BY nombre");
        for (String[] f : filas) {
            lista.add(new Categoria(Integer.parseInt(f[0]), f[1], "1".equals(f[2])));
        }
        return lista;
    }

    public List<Subcategoria> listarSubcategoriasPorCategoria(int idCategoria) {
        List<Subcategoria> lista = new ArrayList<>();
        ArrayList<String[]> filas = baseDatos.consultar(
                "Subcategorias",
                "id_subcategoria, id_categoria, nombre, activo",
                "activo = 1 AND id_categoria = ? ORDER BY nombre",
                idCategoria
        );
        for (String[] f : filas) {
            lista.add(new Subcategoria(Integer.parseInt(f[0]), Integer.parseInt(f[1]), f[2], "1".equals(f[3])));
        }
        return lista;
    }

    // ==================== PRODUCTOS (CRUD + BAJA LOGICA) ====================

    @Override
    public List<Producto> listar() {
        return buscarProductos("", null, false);
    }

    public List<Producto> buscarProductos(String filtro, Integer idCategoria, boolean incluirInactivos) {
        List<Producto> lista = new ArrayList<>();
        String tabla = "((Productos p INNER JOIN Categorias c ON p.id_categoria = c.id_categoria) "
                + "INNER JOIN Subcategorias s ON p.id_subcategoria = s.id_subcategoria)";
        String campos = "p.id_producto, p.codigo, p.nombre, p.id_categoria, p.id_subcategoria, "
                + "c.nombre, s.nombre, p.precio_compra, p.precio_venta, p.stock, p.stock_minimo, p.ruta_imagen, p.activo";

        StringBuilder cond = new StringBuilder("1=1");
        if (!incluirInactivos) {
            cond.append(" AND p.activo = 1");
        }
        if (idCategoria != null && idCategoria > 0) {
            cond.append(" AND p.id_categoria = ").append(idCategoria);
        }
        if (filtro != null && !filtro.trim().isEmpty()) {
            String seguro = filtro.trim().replace("'", "''").toLowerCase();
            cond.append(" AND (LCASE(p.codigo) LIKE '%").append(seguro)
                .append("%' OR LCASE(p.nombre) LIKE '%").append(seguro).append("%')");
        }
        cond.append(" ORDER BY p.id_producto ASC");

        ArrayList<String[]> filas = baseDatos.consultar(tabla, campos, cond.toString());
        for (String[] f : filas) {
            Producto p = mapearProducto(f);
            lista.add(p);
        }
        return lista;
    }

    public Producto buscarProductoPorId(int idProducto) {
        String tabla = "((Productos p INNER JOIN Categorias c ON p.id_categoria = c.id_categoria) "
                + "INNER JOIN Subcategorias s ON p.id_subcategoria = s.id_subcategoria)";
        String campos = "p.id_producto, p.codigo, p.nombre, p.id_categoria, p.id_subcategoria, "
                + "c.nombre, s.nombre, p.precio_compra, p.precio_venta, p.stock, p.stock_minimo, p.ruta_imagen, p.activo";
        ArrayList<String[]> filas = baseDatos.consultar(tabla, campos, "p.id_producto = ?", idProducto);
        if (filas.isEmpty()) {
            return null;
        }
        return mapearProducto(filas.get(0));
    }

    public Producto buscarProductoPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String tabla = "((Productos p INNER JOIN Categorias c ON p.id_categoria = c.id_categoria) "
                + "INNER JOIN Subcategorias s ON p.id_subcategoria = s.id_subcategoria)";
        String campos = "p.id_producto, p.codigo, p.nombre, p.id_categoria, p.id_subcategoria, "
                + "c.nombre, s.nombre, p.precio_compra, p.precio_venta, p.stock, p.stock_minimo, p.ruta_imagen, p.activo";
        ArrayList<String[]> filas = baseDatos.consultar(tabla, campos, "p.activo = 1 AND UCASE(p.codigo) = ?", codigo.trim().toUpperCase());
        if (filas.isEmpty()) {
            return null;
        }
        return mapearProducto(filas.get(0));
    }

    public String generarSiguienteCodigo() {
        ArrayList<String[]> filas = baseDatos.consultar("Productos", "MAX(id_producto)", "");
        int siguiente = 1;
        if (!filas.isEmpty() && filas.get(0)[0] != null) {
            siguiente = Integer.parseInt(filas.get(0)[0]) + 1;
        }
        return String.format("AB-%04d", siguiente);
    }

    @Override
    public boolean agregar(Producto p) {
        String sql = "INSERT INTO Productos (codigo, nombre, id_categoria, id_subcategoria, "
                + "precio_compra, precio_venta, stock, stock_minimo, ruta_imagen, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";
        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getIdCategoria());
            ps.setInt(4, p.getIdSubcategoria());
            ps.setDouble(5, p.getPrecioCompra());
            ps.setDouble(6, p.getPrecioVenta());
            ps.setInt(7, p.getStock());
            ps.setInt(8, p.getStockMinimo());
            ps.setString(9, p.getRutaImagen() == null ? "" : p.getRutaImagen());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al agregar producto: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean actualizar(Producto p) {
        String sql = "UPDATE Productos SET codigo = ?, nombre = ?, id_categoria = ?, id_subcategoria = ?, "
                + "precio_compra = ?, precio_venta = ?, stock = ?, stock_minimo = ?, ruta_imagen = ? "
                + "WHERE id_producto = ?";
        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getIdCategoria());
            ps.setInt(4, p.getIdSubcategoria());
            ps.setDouble(5, p.getPrecioCompra());
            ps.setDouble(6, p.getPrecioVenta());
            ps.setInt(7, p.getStock());
            ps.setInt(8, p.getStockMinimo());
            ps.setString(9, p.getRutaImagen() == null ? "" : p.getRutaImagen());
            ps.setInt(10, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminarLogico(int idProducto) {
        baseDatos.modificar("Productos", "activo", "0", "id_producto = " + idProducto);
        return true;
    }

    public boolean reactivarProducto(int idProducto) {
        baseDatos.modificar("Productos", "activo", "1", "id_producto = " + idProducto);
        return true;
    }

    private Producto mapearProducto(String[] f) {
        Producto p = new Producto(
                Integer.parseInt(f[0]),
                f[1],
                f[2],
                Integer.parseInt(f[3]),
                Integer.parseInt(f[4]),
                Double.parseDouble(f[7]),
                Double.parseDouble(f[8]),
                Integer.parseInt(f[9]),
                Integer.parseInt(f[10]),
                f[11],
                "1".equals(f[12])
        );
        p.setNombreCategoria(f[5]);
        p.setNombreSubcategoria(f[6]);
        return p;
    }

    // ==================== INVENTARIO ====================

    public List<Producto> listarProductosStockBajo() {
        List<Producto> lista = new ArrayList<>();
        for (Producto p : listar()) {
            if (p.isStockBajo()) {
                lista.add(p);
            }
        }
        return lista;
    }

    public boolean registrarMovimientoInventario(int idProducto, String tipo, int cantidad, String motivo) {
        Producto prod = buscarProductoPorId(idProducto);
        if (prod == null || cantidad <= 0) {
            return false;
        }

        int nuevoStock = prod.getStock();
        if ("ENTRADA".equalsIgnoreCase(tipo)) {
            nuevoStock += cantidad;
        } else if ("SALIDA".equalsIgnoreCase(tipo)) {
            if (prod.getStock() < cantidad) {
                return false;
            }
            nuevoStock -= cantidad;
        } else if ("AJUSTE".equalsIgnoreCase(tipo)) {
            nuevoStock = cantidad;
        } else {
            return false;
        }

        baseDatos.modificar("Productos", "stock", String.valueOf(nuevoStock), "id_producto = " + idProducto);

        String fecha = LocalDateTime.now().format(FORMATO_FECHA);
        String sql = "INSERT INTO MovimientosInventario (id_producto, tipo, cantidad, motivo, fecha) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConexion().prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            ps.setString(2, tipo.toUpperCase());
            ps.setInt(3, cantidad);
            ps.setString(4, motivo);
            ps.setString(5, fecha);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar movimiento: " + e.getMessage());
            return false;
        }
    }

    public List<MovimientoInventario> listarMovimientos() {
        List<MovimientoInventario> lista = new ArrayList<>();
        String tabla = "MovimientosInventario m INNER JOIN Productos p ON m.id_producto = p.id_producto";
        String campos = "m.id_movimiento, m.id_producto, p.codigo, p.nombre, m.tipo, m.cantidad, m.motivo, m.fecha";
        ArrayList<String[]> filas = baseDatos.consultar(tabla, campos, "1=1 ORDER BY m.id_movimiento DESC");
        for (String[] f : filas) {
            MovimientoInventario mov = new MovimientoInventario(
                    Integer.parseInt(f[0]),
                    Integer.parseInt(f[1]),
                    f[4],
                    Integer.parseInt(f[5]),
                    f[6],
                    f[7]
            );
            mov.setCodigoProducto(f[2]);
            mov.setNombreProducto(f[3]);
            lista.add(mov);
        }
        return lista;
    }

    // ==================== VENTAS ====================

    public Venta registrarVenta(List<DetalleVenta> carrito, double descuento) throws SQLException {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("El carrito de compras esta vacio.");
        }

        double subtotal = 0.0;
        for (DetalleVenta item : carrito) {
            Producto prod = buscarProductoPorId(item.getIdProducto());
            if (prod == null || prod.getStock() < item.getCantidad()) {
                throw new IllegalStateException("Stock insuficiente para: " + item.getNombreProducto());
            }
            subtotal += item.getSubtotal();
        }

        subtotal = redondear(subtotal);
        double descAplicado = Math.max(0.0, Math.min(descuento, subtotal));
        double baseImponible = subtotal - descAplicado;
        double impuesto = redondear(baseImponible * TASA_IVA);
        double total = redondear(baseImponible + impuesto);
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);
        String folio = generarSiguienteFolioVenta();

        Connection conn = getConexion();
        conn.setAutoCommit(false);

        try {
            int idVenta = -1;
            String sqlVenta = "INSERT INTO Ventas (folio, fecha, subtotal, descuento, impuesto, total, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, folio);
                ps.setString(2, fecha);
                ps.setDouble(3, subtotal);
                ps.setDouble(4, descAplicado);
                ps.setDouble(5, impuesto);
                ps.setDouble(6, total);
                ps.setString(7, "COMPLETADA");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idVenta = rs.getInt(1);
                    }
                }
            }

            String sqlDet = "INSERT INTO DetalleVentas (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
            String sqlStock = "UPDATE Productos SET stock = stock - ? WHERE id_producto = ?";
            String sqlMov = "INSERT INTO MovimientosInventario (id_producto, tipo, cantidad, motivo, fecha) VALUES (?, 'SALIDA', ?, ?, ?)";

            try (PreparedStatement psDet = conn.prepareStatement(sqlDet);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock);
                 PreparedStatement psMov = conn.prepareStatement(sqlMov)) {

                for (DetalleVenta item : carrito) {
                    psDet.setInt(1, idVenta);
                    psDet.setInt(2, item.getIdProducto());
                    psDet.setInt(3, item.getCantidad());
                    psDet.setDouble(4, item.getPrecioUnitario());
                    psDet.setDouble(5, item.getSubtotal());
                    psDet.executeUpdate();

                    psStock.setInt(1, item.getCantidad());
                    psStock.setInt(2, item.getIdProducto());
                    psStock.executeUpdate();

                    psMov.setInt(1, item.getIdProducto());
                    psMov.setInt(2, item.getCantidad());
                    psMov.setString(3, "Venta " + folio);
                    psMov.setString(4, fecha);
                    psMov.executeUpdate();
                }
            }

            conn.commit();
            return new Venta(idVenta, folio, fecha, subtotal, descAplicado, impuesto, total, "COMPLETADA");
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private String generarSiguienteFolioVenta() {
        ArrayList<String[]> filas = baseDatos.consultar("Ventas", "MAX(id_venta)", "");
        int siguiente = 1;
        if (!filas.isEmpty() && filas.get(0)[0] != null) {
            siguiente = Integer.parseInt(filas.get(0)[0]) + 1;
        }
        return String.format("VTA-2026-%04d", siguiente);
    }

    public List<Venta> listarVentas() {
        List<Venta> lista = new ArrayList<>();
        ArrayList<String[]> filas = baseDatos.consultar(
                "Ventas",
                "id_venta, folio, fecha, subtotal, descuento, impuesto, total, estado",
                "1=1 ORDER BY id_venta DESC"
        );
        for (String[] f : filas) {
            lista.add(new Venta(
                    Integer.parseInt(f[0]),
                    f[1],
                    f[2],
                    Double.parseDouble(f[3]),
                    Double.parseDouble(f[4]),
                    Double.parseDouble(f[5]),
                    Double.parseDouble(f[6]),
                    f[7]
            ));
        }
        return lista;
    }

    public List<DetalleVenta> listarDetalleVenta(int idVenta) {
        List<DetalleVenta> lista = new ArrayList<>();
        String tabla = "DetalleVentas d INNER JOIN Productos p ON d.id_producto = p.id_producto";
        String campos = "d.id_detalle, d.id_venta, d.id_producto, p.codigo, p.nombre, d.cantidad, d.precio_unitario";
        ArrayList<String[]> filas = baseDatos.consultar(tabla, campos, "d.id_venta = ?", idVenta);
        for (String[] f : filas) {
            lista.add(new DetalleVenta(
                    Integer.parseInt(f[0]),
                    Integer.parseInt(f[1]),
                    Integer.parseInt(f[2]),
                    f[3],
                    f[4],
                    Integer.parseInt(f[5]),
                    Double.parseDouble(f[6])
            ));
        }
        return lista;
    }

    // ==================== DEVOLUCIONES ====================

    public Devolucion registrarDevolucion(Venta venta, String tipo, String motivo, List<DetalleVenta> itemsDevueltos) throws SQLException {
        if (venta == null || itemsDevueltos == null || itemsDevueltos.isEmpty()) {
            throw new IllegalArgumentException("Seleccione una venta y al menos un producto a devolver.");
        }

        double totalDevuelto = 0.0;
        for (DetalleVenta item : itemsDevueltos) {
            totalDevuelto += item.getSubtotal();
        }
        totalDevuelto = redondear(totalDevuelto);
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);

        Connection conn = getConexion();
        conn.setAutoCommit(false);

        try {
            int idDevolucion = -1;
            String sqlDev = "INSERT INTO Devoluciones (id_venta, fecha, tipo, motivo, total_devuelto) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlDev, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, venta.getId());
                ps.setString(2, fecha);
                ps.setString(3, tipo.toUpperCase());
                ps.setString(4, motivo);
                ps.setDouble(5, totalDevuelto);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idDevolucion = rs.getInt(1);
                    }
                }
            }

            String sqlDetDev = "INSERT INTO DetalleDevoluciones (id_devolucion, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";
            String sqlStock = "UPDATE Productos SET stock = stock + ? WHERE id_producto = ?";
            String sqlMov = "INSERT INTO MovimientosInventario (id_producto, tipo, cantidad, motivo, fecha) VALUES (?, 'ENTRADA', ?, ?, ?)";

            try (PreparedStatement psDet = conn.prepareStatement(sqlDetDev);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock);
                 PreparedStatement psMov = conn.prepareStatement(sqlMov)) {

                for (DetalleVenta item : itemsDevueltos) {
                    psDet.setInt(1, idDevolucion);
                    psDet.setInt(2, item.getIdProducto());
                    psDet.setInt(3, item.getCantidad());
                    psDet.setDouble(4, item.getSubtotal());
                    psDet.executeUpdate();

                    psStock.setInt(1, item.getCantidad());
                    psStock.setInt(2, item.getIdProducto());
                    psStock.executeUpdate();

                    psMov.setInt(1, item.getIdProducto());
                    psMov.setInt(2, item.getCantidad());
                    psMov.setString(3, "Devolucion " + tipo + " de " + venta.getFolio());
                    psMov.setString(4, fecha);
                    psMov.executeUpdate();
                }
            }

            String nuevoEstado = "TOTAL".equalsIgnoreCase(tipo) ? "DEVUELTA_TOTAL" : "DEVUELTA_PARCIAL";
            try (PreparedStatement psUpd = conn.prepareStatement("UPDATE Ventas SET estado = ? WHERE id_venta = ?")) {
                psUpd.setString(1, nuevoEstado);
                psUpd.setInt(2, venta.getId());
                psUpd.executeUpdate();
            }

            conn.commit();
            return new Devolucion(idDevolucion, venta.getId(), venta.getFolio(), fecha, tipo.toUpperCase(), motivo, totalDevuelto);
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public List<Devolucion> listarDevoluciones() {
        List<Devolucion> lista = new ArrayList<>();
        String tabla = "Devoluciones d INNER JOIN Ventas v ON d.id_venta = v.id_venta";
        String campos = "d.id_devolucion, d.id_venta, v.folio, d.fecha, d.tipo, d.motivo, d.total_devuelto";
        ArrayList<String[]> filas = baseDatos.consultar(tabla, campos, "1=1 ORDER BY d.id_devolucion DESC");
        for (String[] f : filas) {
            lista.add(new Devolucion(
                    Integer.parseInt(f[0]),
                    Integer.parseInt(f[1]),
                    f[2],
                    f[3],
                    f[4],
                    f[5],
                    Double.parseDouble(f[6])
            ));
        }
        return lista;
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}