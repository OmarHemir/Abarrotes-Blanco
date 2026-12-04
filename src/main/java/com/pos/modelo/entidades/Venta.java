package com.pos.modelo.entidades;

public class Venta extends EntidadBase {
    private String folio;
    private String fecha;
    private double subtotal;
    private double descuento;
    private double impuesto;
    private double total;
    private String estado;

    public Venta() {
        super();
    }

    public Venta(int id, String folio, String fecha, double subtotal, double descuento,
                 double impuesto, double total, String estado) {
        super(id, true);
        this.folio = folio;
        this.fecha = fecha;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.impuesto = impuesto;
        this.total = total;
        this.estado = estado;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    public double getImpuesto() {
        return impuesto;
    }

    public void setImpuesto(double impuesto) {
        this.impuesto = impuesto;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String getResumen() {
        return folio + " | $" + String.format("%.2f", total) + " (" + estado + ")";
    }

    @Override
    public String toString() {
        return folio + " - $" + String.format("%.2f", total);
    }
}