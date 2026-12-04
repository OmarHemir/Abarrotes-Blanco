package com.pos.modelo.entidades;

public class Usuario {
    private int id;
    private String username;
    private String nombreCompleto;
    private String rol; // ADMINISTRADOR o CAJERO
    private boolean activo;

    public Usuario(int id, String username, String nombreCompleto, String rol, boolean activo) {
        this.id = id;
        this.username = username;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.activo = activo;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getRol() { return rol; }
    public boolean isActivo() { return activo; }

    public boolean esAdmin() {
        return "ADMINISTRADOR".equalsIgnoreCase(rol);
    }
}