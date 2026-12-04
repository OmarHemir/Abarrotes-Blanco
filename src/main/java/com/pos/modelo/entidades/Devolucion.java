package com.pos.modelo.entidades;

public class Devolucion extends EntidadBase {
    private int idVenta;
    private String folioVenta;
    private String fecha;
    private String tipo;
    private String motivo;
    private double totalDevuelto;

    public Devolucion() {
        super();
    }

    public Devolucion(int id, int idVenta, String folioVenta, String fecha,
                      String tipo, String motivo, double totalDevuelto) {
        super(id, true);
        this.idVenta = idVenta;
        this.folioVenta = folioVenta;
        this.fecha = fecha;
        this.tipo = tipo;
        this.motivo = motivo;
        this.totalDevuelto = totalDevuelto;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public String getFolioVenta() {
        return folioVenta;
    }

    public void setFolioVenta(String folioVenta) {
        this.folioVenta = folioVenta;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public double getTotalDevuelto() {
        return totalDevuelto;
    }

    public void setTotalDevuelto(double totalDevuelto) {
        this.totalDevuelto = totalDevuelto;
    }

    @Override
    public String getResumen() {
        return "Devolucion " + tipo + " (" + folioVenta + ") - $" + String.format("%.2f", totalDevuelto);
    }
}