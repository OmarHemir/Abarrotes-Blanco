package com.pos.modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.pos.modelo.entidades.Usuario;
import com.pos.util.InicializadorBD;
import com.pos.util.SeguridadUtil;

public class GestorUsuarios {

    public Usuario autenticar(String username, String passwordPlano) {
        if (username == null || passwordPlano == null) {
            return null;
        }

        String hash = SeguridadUtil.encriptarSHA256(passwordPlano.trim());
        String sql = "SELECT id_usuario, username, nombre_completo, rol, activo FROM Usuarios "
                   + "WHERE username = ? AND password_hash = ? AND activo = 1";

        Conexion_Access conexionAccess = new Conexion_Access("", InicializadorBD.RUTA_BD, "", "");
        Connection conn = conexionAccess.getConexion();
        if (conn == null) {
            return null;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, hash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id_usuario"),
                            rs.getString("username"),
                            rs.getString("nombre_completo"),
                            rs.getString("rol"),
                            rs.getInt("activo") == 1
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al autenticar usuario: " + e.getMessage());
        } finally {
            conexionAccess.cerrarConexion();
        }
        return null;
    }
}