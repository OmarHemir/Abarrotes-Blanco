package com.pos.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.imageio.ImageIO;

import com.pos.modelo.Conexion_Access;

public class InicializadorBD {

    public static final String RUTA_BD = "datos/AbarrotesBlanco.accdb";
    public static final String RUTA_IMAGENES = "datos/imagenes";
    public static final String RUTA_LOGO = "datos/logo_abarrotes_blanco.png";

    private static final Color[] PALETA_COLORES = {
        new Color(192, 57, 43), new Color(41, 128, 185), new Color(211, 84, 0), new Color(39, 174, 96),
        new Color(142, 68, 173), new Color(243, 156, 18), new Color(22, 160, 133), new Color(127, 140, 141),
        new Color(183, 28, 28), new Color(21, 101, 192), new Color(46, 125, 50), new Color(230, 81, 0),
        new Color(106, 27, 154), new Color(0, 131, 143), new Color(85, 139, 47), new Color(78, 52, 46),
        new Color(55, 71, 79), new Color(198, 40, 40), new Color(40, 53, 147), new Color(0, 105, 92)
    };

    private static final Object[][][] CATALOGO = {
        {{"Refrescos"}, {"De Cola", "Coca-Cola", "Pepsi", "Red Cola", "Big Cola", "Dr Pepper", "600 ml", "2 L", "18", "34"},
                        {"De Sabores", "Fanta Naranja", "Sprite Lima", "Fresca Toronja", "Manzanita Sol", "Mirinda Naranja", "600 ml", "2 L", "17", "32"}},
        {{"Aguas y Jugos"}, {"Agua Embotellada", "Agua Ciel", "Agua Bonafont", "Agua Epura", "Agua Skarch", "Agua Mineral Penafiel", "1 L", "1.5 L", "12", "16"},
                            {"Jugos y Nectares", "Jugo Jumex Mango", "Jugo Del Valle Manzana", "Boing Guayaba", "Jugo Ades Soya", "Te Fuze Tea Limon", "355 ml", "1 L", "14", "26"}},
        {{"Cervezas"}, {"Cerveza Clara", "Corona Extra", "Victoria", "Tecate Light", "Carta Blanca", "Pacifico Clara", "Lata 355 ml", "Media 355 ml", "20", "23"},
                       {"Cerveza Oscura", "Negra Modelo", "Indio", "Leon Oscura", "Bohemia Oscura", "Noche Buena", "Lata 355 ml", "Media 355 ml", "22", "26"}},
        {{"Lacteos"}, {"Leches", "Leche Lala Entera", "Leche Alpura Clasica", "Leche Santa Clara", "Leche Nutri", "Leche Evaporada Carnation", "1 L", "Caja 1.5 L", "24", "34"},
                      {"Yogures y Cremas", "Yogurt Lala Fresa", "Yogurt Danone Natural", "Yogurt Yoplait Bebible", "Crema Lala Acidificada", "Crema Alpura", "220 g", "450 g", "16", "32"}},
        {{"Quesos y Carnes Frias"}, {"Quesos", "Queso Panela Lala", "Queso Manchego Nochebuena", "Queso Oaxaca Esmeralda", "Queso Amarillo Kraft", "Queso Crema Philadelphia", "200 g", "400 g", "36", "68"},
                                    {"Embutidos", "Jamon Fud Virginia", "Salchicha Fud Viena", "Chorizo Chimex", "Tocino Kir Ahumado", "Mortadela San Rafael", "250 g", "500 g", "30", "56"}},
        {{"Botanas"}, {"Papas y Frituras", "Sabritas Original", "Doritos Nacho", "Ruffles Queso", "Cheetos Torciditos", "Takis Fuego", "45 g", "170 g", "18", "46"},
                      {"Cacahuates y Semillas", "Cacahuates Kacang", "Cacahuate Japones Nishiyama", "Maizero Salado", "Pistaches Botaneros", "Pepitas Tostadas", "70 g", "180 g", "15", "38"}},
        {{"Galletas"}, {"Galletas Dulces", "Galletas Marias Gamesa", "Galletas Emperador Chocolate", "Galletas Principe Marinela", "Galletas Chokis", "Galletas Oreo", "Paquete Chico", "Tubo Familiar", "16", "34"},
                       {"Galletas Saladas", "Saladas Gamesa", "Crackets", "Ritz Original", "Habaneras Integrales", "Tostadas Sanissimo", "Paquete 180 g", "Caja 360 g", "18", "36"}},
        {{"Panaderia"}, {"Pan de Caja", "Pan Blanco Bimbo", "Pan Integral Bimbo", "Medias Noches Bimbo", "Bimbollos", "Pan Tostado Bimbo", "Chico", "Grande", "34", "48"},
                        {"Pan Dulce Empacado", "Gansito Marinela", "Pinguinos Marinela", "Mantecadas Bimbo", "Donas Azucaradas Bimbo", "Roles de Canela Bimbo", "Individual", "Paquete Familiar", "18", "38"}},
        {{"Dulceria"}, {"Chocolates", "Chocolate Carlos V", "Snickers", "Milky Way", "Bocadin", "Kinder Delice", "Individual", "Paquete 4 pzs", "12", "42"},
                       {"Caramelos y Gomitas", "Pulparindo", "Paleta Payaso", "Panditas Ricolino", "Mazapan De la Rosa", "Chicles Trident", "Pieza", "Bolsa Surtida", "8", "30"}},
        {{"Enlatados"}, {"Verduras y Chiles", "Chiles Jalapenos La Costena", "Elote Dorado Herdez", "Chicharos con Zanahoria", "Frijoles Bayos Isadora", "Chipotles Adobados San Marcos", "220 g", "440 g", "16", "28"},
                        {"Atun y Sardinas", "Atun Dolores en Agua", "Atun Tuny en Aceite", "Atun Herdez", "Sardinas en Tomate Guaymex", "Ensalada de Atun Mazatun", "140 g", "295 g", "22", "42"}},
        {{"Granos y Semillas"}, {"Arroz y Frijol", "Arroz Verde Valle", "Arroz Schettino", "Frijol Negro Verde Valle", "Frijol Pinto Bueno", "Lentejas La Merced", "500 g", "1 kg", "22", "42"},
                                {"Pastas y Sopas", "Sopa de Fideo La Moderna", "Spaghetti Barilla", "Codito La Moderna", "Sopa Instantanea Maruchan", "Consome Knorr Suiza", "200 g", "500 g", "11", "24"}},
        {{"Aceites y Condimentos"}, {"Aceites y Vinagres", "Aceite Nutrioli", "Aceite 1-2-3", "Aceite Capullo", "Aceite de Oliva Carbonell", "Vinagre Blanco Clemente Jacques", "500 ml", "1 L", "28", "52"},
                                    {"Salsas y Aderezos", "Salsa Valentina", "Salsa Botanera", "Catsup Heinz", "Mayonesa McCormick", "Mostaza Frenchs", "250 g", "500 g", "20", "40"}},
        {{"Cafe y Cereales"}, {"Cafe y Te", "Nescafe Clasico", "Cafe Legal Soluble", "Cafe Andatti Molido", "Te Manzanilla McCormick", "Chocolate Abuelita", "100 g", "225 g", "34", "72"},
                              {"Cereales y Avena", "Corn Flakes Kelloggs", "Zucaritas", "Choco Krispis", "Avena Quaker", "Granola Vital", "300 g", "600 g", "32", "64"}},
        {{"Harinas y Azucar"}, {"Harinas", "Harina de Maiz Maseca", "Harina de Trigo Selecta", "Harina Hot Cakes Pronto", "Maizena Fecula", "Pan Molido Bimbo", "500 g", "1 kg", "18", "34"},
                               {"Azucar y Endulzantes", "Azucar Estandar Zulka", "Azucar Morena", "Miel de Abeja Carlota", "Endulzante Splenda", "Sal La Fina", "500 g", "1 kg", "18", "36"}},
        {{"Limpieza del Hogar"}, {"Detergentes", "Detergente Roma", "Detergente Foca", "Detergente Ariel", "Detergente Ace", "Detergente Blanca Nieves", "500 g", "1 kg", "24", "48"},
                                 {"Cloro y Desinfectantes", "Cloralex El Rendidor", "Pinol El Original", "Fabuloso Lavanda", "Maestro Limpio Limon", "Ajax Polvo", "1 L", "2 L", "22", "40"}},
        {{"Trastes y Lavanderia"}, {"Lavatrastes", "Salvo Limon", "Axion Limon", "Eficaz Liquido", "Fibra Scotch Brite", "Esponja Doble Uso", "500 ml", "900 ml", "24", "42"},
                                   {"Suavizantes y Jabones", "Suavitel Fresca Primavera", "Downy Libre Enjuague", "Jabon Zote Blanco", "Jabon Zote Rosa", "Jabon Lirio", "400 g", "850 ml", "22", "38"}},
        {{"Higiene Personal"}, {"Jabones y Shampoo", "Jabon Palmolive", "Jabon Dove", "Shampoo Head and Shoulders", "Shampoo Sedal", "Desodorante Rexona", "Individual", "Familiar", "22", "68"},
                               {"Cuidado Bucal", "Pasta Colgate Triple Accion", "Pasta Crest Complete", "Cepillo Dental Colgate", "Enjuague Listerine", "Hilo Dental Oral-B", "Chico", "Grande", "26", "54"}},
        {{"Papel y Desechables"}, {"Papel Higienico y Servilletas", "Papel Petalo Ultra", "Papel Regio Rinde+", "Papel Suavel", "Servilletas Petalo", "Toallas de Cocina Regio", "Paquete 4 rollos", "Paquete 12 rollos", "28", "76"},
                                  {"Vasos y Platos", "Vasos Desechables Reyma", "Platos Pastelero", "Cucharas Plasticas", "Bolsas para Basura Costal", "Papel Aluminio Reynolds", "Paquete 25 pzs", "Paquete 50 pzs", "20", "38"}},
        {{"Bebes y Mascotas"}, {"Panales y Toallitas", "Panales Huggies UltraConfort", "Panales Chicolastic", "Toallitas Humedas Huggies", "Talco Mennen", "Papilla Gerber Manzana", "Chico", "Grande", "24", "95"},
                               {"Alimento para Mascotas", "Croquetas Pedigree", "Croquetas Dog Chow", "Croquetas Ganador", "Sobre Whiskas Pollo", "Croquetas Cat Chow", "500 g", "2 kg", "18", "88"}},
        {{"Farmacia Basica y Varios"}, {"Analgesicos y Curacion", "Paracetamol 500 mg", "Ibuprofeno 400 mg", "Aspirina Efervescente", "Alcohol Etilico 70", "Curitas Band-Aid", "Caja Chica", "Caja Grande", "24", "48"},
                                       {"Pilas y Encendedores", "Pilas Duracell AA", "Pilas Energizer AAA", "Encendedor BIC", "Veladora de Vaso", "Cerillos Clasicos", "Pieza", "Paquete 4 pzs", "16", "58"}}
    };

    public static void main(String[] args) {
        System.out.println("Iniciando creacion de base de datos Abarrotes Blanco...");
        inicializarTodo();
    }

    public static void inicializarTodo() {
        File dirImagenes = new File(RUTA_IMAGENES);
        if (!dirImagenes.exists()) {
            dirImagenes.mkdirs();
        }

        generarLogo();

        Conexion_Access conexionAccess = new Conexion_Access("", RUTA_BD, "", "");
        Connection conn = conexionAccess.getConexion();
        if (conn == null) {
            System.err.println("No se pudo obtener la conexion a Access.");
            return;
        }

        try {
            crearTablas(conn);
            poblarUsuariosIniciales(conn);
            if (!tieneProductos(conn)) {
                poblarCatalogo(conn);
                System.out.println("Base de datos creada con exito: 20 categorias, 40 subcategorias, 420 productos y 420 imagenes.");
            } else {
                System.out.println("La base de datos ya contiene productos. No se duplicaron registros.");
            }
        } catch (SQLException e) {
            System.err.println("Error durante la inicializacion: " + e.getMessage());
            e.printStackTrace();
        } finally {
            conexionAccess.cerrarConexion();
        }
    }

    private static void crearTablas(Connection conn) throws SQLException {
        String[] sentencias = {
            "CREATE TABLE Categorias (id_categoria COUNTER PRIMARY KEY, nombre VARCHAR(100), activo INTEGER)",
            "CREATE TABLE Subcategorias (id_subcategoria COUNTER PRIMARY KEY, id_categoria INTEGER, nombre VARCHAR(100), activo INTEGER)",
            "CREATE TABLE Productos (id_producto COUNTER PRIMARY KEY, codigo VARCHAR(30), nombre VARCHAR(150), id_categoria INTEGER, id_subcategoria INTEGER, precio_compra DOUBLE, precio_venta DOUBLE, stock INTEGER, stock_minimo INTEGER, ruta_imagen VARCHAR(255), activo INTEGER)",
            "CREATE TABLE MovimientosInventario (id_movimiento COUNTER PRIMARY KEY, id_producto INTEGER, tipo VARCHAR(20), cantidad INTEGER, motivo VARCHAR(200), fecha VARCHAR(30))",
            "CREATE TABLE Ventas (id_venta COUNTER PRIMARY KEY, folio VARCHAR(30), fecha VARCHAR(30), subtotal DOUBLE, descuento DOUBLE, impuesto DOUBLE, total DOUBLE, estado VARCHAR(20))",
            "CREATE TABLE DetalleVentas (id_detalle COUNTER PRIMARY KEY, id_venta INTEGER, id_producto INTEGER, cantidad INTEGER, precio_unitario DOUBLE, subtotal DOUBLE)",
            "CREATE TABLE Devoluciones (id_devolucion COUNTER PRIMARY KEY, id_venta INTEGER, fecha VARCHAR(30), tipo VARCHAR(20), motivo VARCHAR(200), total_devuelto DOUBLE)",
            "CREATE TABLE DetalleDevoluciones (id_det_dev COUNTER PRIMARY KEY, id_devolucion INTEGER, id_producto INTEGER, cantidad INTEGER, subtotal DOUBLE)",
            "CREATE TABLE Usuarios (id_usuario COUNTER PRIMARY KEY, username VARCHAR(50), password_hash VARCHAR(64), nombre_completo VARCHAR(120), rol VARCHAR(20), activo INTEGER)"
        };

        try (Statement st = conn.createStatement()) {
            for (String sql : sentencias) {
                try {
                    st.executeUpdate(sql);
                } catch (SQLException e) {
                    String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
                    if (!msg.contains("already exists") && !msg.contains("ya existe")) {
                        throw e;
                    }
                }
            }
        }
        System.out.println("Tablas verificadas/creadas correctamente.");
    }

    private static void poblarUsuariosIniciales(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Usuarios")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String sql = "INSERT INTO Usuarios (username, password_hash, nombre_completo, rol, activo) VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, SeguridadUtil.encriptarSHA256("admin123"));
            ps.setString(3, "Administrador General");
            ps.setString(4, "ADMINISTRADOR");
            ps.executeUpdate();

            ps.setString(1, "cajero");
            ps.setString(2, SeguridadUtil.encriptarSHA256("cajero123"));
            ps.setString(3, "Cajero Turno Matutino");
            ps.setString(4, "CAJERO");
            ps.executeUpdate();
        }
        System.out.println("Usuarios iniciales creados (admin / cajero).");
    }

    private static boolean tieneProductos(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Productos")) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private static void poblarCatalogo(Connection conn) throws SQLException {
        conn.setAutoCommit(false);

        String sqlCat = "INSERT INTO Categorias (nombre, activo) VALUES (?, 1)";
        String sqlSub = "INSERT INTO Subcategorias (id_categoria, nombre, activo) VALUES (?, ?, 1)";
        String sqlProd = "INSERT INTO Productos (codigo, nombre, id_categoria, id_subcategoria, precio_compra, precio_venta, stock, stock_minimo, ruta_imagen, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";

        int idCategoria = 0;
        int idSubcategoria = 0;
        int contadorProducto = 0;

        try (PreparedStatement psCat = conn.prepareStatement(sqlCat);
             PreparedStatement psSub = conn.prepareStatement(sqlSub);
             PreparedStatement psProd = conn.prepareStatement(sqlProd)) {

            for (int c = 0; c < CATALOGO.length; c++) {
                idCategoria++;
                String nombreCat = (String) CATALOGO[c][0][0];
                psCat.setString(1, nombreCat);
                psCat.addBatch();

                Color colorCat = PALETA_COLORES[c % PALETA_COLORES.length];

                for (int s = 1; s <= 2; s++) {
                    idSubcategoria++;
                    Object[] sub = CATALOGO[c][s];
                    String nombreSub = (String) sub[0];
                    psSub.setInt(1, idCategoria);
                    psSub.setString(2, nombreSub);
                    psSub.addBatch();

                    String pres1 = (String) sub[6];
                    String pres2 = (String) sub[7];
                    double base1 = Double.parseDouble((String) sub[8]);
                    double base2 = Double.parseDouble((String) sub[9]);

                    for (int p = 1; p <= 5; p++) {
                        String nombreBase = (String) sub[p];
                        String[] presentaciones = {pres1, pres2};
                        double[] preciosBase = {base1 + (p - 1) * 1.5, base2 + (p - 1) * 2.5};

                        for (int k = 0; k < 2; k++) {
                            contadorProducto++;
                            agregarProductoBatch(psProd, contadorProducto, nombreBase + " " + presentaciones[k],
                                    idCategoria, idSubcategoria, preciosBase[k], nombreCat, colorCat);
                        }

                        if (s == 1 && p == 1) {
                            contadorProducto++;
                            agregarProductoBatch(psProd, contadorProducto, nombreBase + " Paquete Ahorro",
                                    idCategoria, idSubcategoria, base2 * 1.45, nombreCat, colorCat);
                        }
                    }
                }
            }

            psCat.executeBatch();
            psSub.executeBatch();
            psProd.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private static void agregarProductoBatch(PreparedStatement psProd, int contadorProducto, String nombreCompleto,
            int idCategoria, int idSubcategoria, double precioBase, String nombreCat, Color colorCat) throws SQLException {
        String codigo = String.format("AB-%04d", contadorProducto);
        double precioVenta = Math.round(precioBase * 100.0) / 100.0;
        double precioCompra = Math.round((precioVenta * 0.72) * 100.0) / 100.0;
        int stockMinimo = 10;
        int stock = 18 + (contadorProducto % 45);
        String rutaImg = RUTA_IMAGENES + "/" + codigo + ".png";

        psProd.setString(1, codigo);
        psProd.setString(2, nombreCompleto);
        psProd.setInt(3, idCategoria);
        psProd.setInt(4, idSubcategoria);
        psProd.setDouble(5, precioCompra);
        psProd.setDouble(6, precioVenta);
        psProd.setInt(7, stock);
        psProd.setInt(8, stockMinimo);
        psProd.setString(9, rutaImg);
        psProd.addBatch();

        generarImagenProducto(rutaImg, codigo, nombreCompleto, nombreCat, colorCat);
    }

    private static void generarImagenProducto(String ruta, String codigo, String nombre, String categoria, Color colorFondo) {
        File archivo = new File(ruta);
        if (archivo.exists()) {
            return;
        }
        BufferedImage img = new BufferedImage(240, 240, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 240, 240);

        g.setColor(colorFondo);
        g.fillRect(0, 0, 240, 62);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("ABARROTES BLANCO", 16, 26);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString(categoria.length() > 26 ? categoria.substring(0, 26) : categoria, 16, 48);

        g.setColor(new Color(44, 62, 80));
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString(codigo, 16, 102);

        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        String linea1 = nombre.length() > 24 ? nombre.substring(0, 24) : nombre;
        String linea2 = nombre.length() > 24 ? nombre.substring(24) : "";
        if (linea2.length() > 24) {
            linea2 = linea2.substring(0, 24);
        }
        g.drawString(linea1, 16, 138);
        if (!linea2.isEmpty()) {
            g.drawString(linea2.trim(), 16, 160);
        }

        g.setColor(colorFondo);
        g.drawRect(4, 4, 231, 231);
        g.dispose();

        try {
            ImageIO.write(img, "png", archivo);
        } catch (IOException e) {
            System.err.println("No se pudo guardar imagen " + ruta + ": " + e.getMessage());
        }
    }

    private static void generarLogo() {
        File archivo = new File(RUTA_LOGO);
        if (archivo.exists()) {
            return;
        }
        BufferedImage img = new BufferedImage(320, 90, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(27, 79, 114));
        g.fillRect(0, 0, 320, 90);

        g.setColor(new Color(241, 196, 15));
        g.fillRect(0, 78, 320, 12);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.drawString("ABARROTES BLANCO", 22, 42);

        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.drawString("Sistema Punto de Venta e Inventario", 22, 65);
        g.dispose();

        try {
            ImageIO.write(img, "png", archivo);
        } catch (IOException e) {
            System.err.println("No se pudo guardar el logo: " + e.getMessage());
        }
    }
}