package com.pos.modelo.entidades;

public class Categoria extends EntidadBase {
    private String nombre;

    public Categoria() {
        super();
    }

    public Categoria(int id, String nombre, boolean activo) {
        super(id, activo);
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String getResumen() {
        return "Categoria [" + id + "] " + nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}