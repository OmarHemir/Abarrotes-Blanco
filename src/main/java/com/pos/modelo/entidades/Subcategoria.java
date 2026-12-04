package com.pos.modelo.entidades;

public class Subcategoria extends EntidadBase {
    private int idCategoria;
    private String nombre;

    public Subcategoria() {
        super();
    }

    public Subcategoria(int id, int idCategoria, String nombre, boolean activo) {
        super(id, activo);
        this.idCategoria = idCategoria;
        this.nombre = nombre;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String getResumen() {
        return "Subcategoria [" + id + "] " + nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}