package com.pos.modelo.entidades;

public class Producto extends EntidadBase {
    private String codigo;
    private String nombre;
    private int idCategoria;
    private int idSubcategoria;
    private String nombreCategoria;
    private String nombreSubcategoria;
    private double precioCompra;
    private double precioVenta;
    private int stock;
    private int stockMinimo;
    private String rutaImagen;

    public Producto() {
        super();
    }

    public Producto(int id, String codigo, String nombre, int idCategoria, int idSubcategoria,
                    double precioCompra, double precioVenta, int stock, int stockMinimo,
                    String rutaImagen, boolean activo) {
        super(id, activo);
        this.codigo = codigo;
        this.nombre = nombre;
        this.idCategoria = idCategoria;
        this.idSubcategoria = idSubcategoria;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.rutaImagen = rutaImagen;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public int getIdSubcategoria() {
        return idSubcategoria;
    }

    public void setIdSubcategoria(int idSubcategoria) {
        this.idSubcategoria = idSubcategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public String getNombreSubcategoria() {
        return nombreSubcategoria;
    }

    public void setNombreSubcategoria(String nombreSubcategoria) {
        this.nombreSubcategoria = nombreSubcategoria;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(double precioCompra) {
        this.precioCompra = precioCompra;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public boolean isStockBajo() {
        return stock <= stockMinimo;
    }

    public String getEstadoStock() {
        return isStockBajo() ? "BAJO" : "NORMAL";
    }

    @Override
    public String getResumen() {
        return codigo + " - " + nombre + " ($" + precioVenta + ")";
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}