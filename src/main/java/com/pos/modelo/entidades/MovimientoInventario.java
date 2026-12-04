package com.pos.modelo.entidades;

public class MovimientoInventario extends EntidadBase {
    private int idProducto;
    private String codigoProducto;
    private String nombreProducto;
    private String tipo;
    private int cantidad;
    private String motivo;
    private String fecha;

    public MovimientoInventario() {
        super();
    }

    public MovimientoInventario(int id, int idProducto, String tipo, int cantidad, String motivo, String fecha) {
        super(id, true);
        this.idProducto = idProducto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.motivo = motivo;
        this.fecha = fecha;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    @Override
    public String getResumen() {
        return tipo + " (" + cantidad + ") - " + motivo;
    }
}