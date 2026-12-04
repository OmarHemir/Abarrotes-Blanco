package com.pos.util;

import com.pos.modelo.entidades.Usuario;

public class Sesion {

    private static Usuario usuarioActual;

    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public static boolean haySesionActiva() {
        return usuarioActual != null;
    }

    public static boolean esAdministrador() {
        return usuarioActual != null && usuarioActual.esAdmin();
    }

    public static void cerrar() {
        usuarioActual = null;
    }
}