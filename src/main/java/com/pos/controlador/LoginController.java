package com.pos.controlador;

import java.io.File;
import java.net.URL;

import com.pos.MainApp;
import com.pos.modelo.GestorUsuarios;
import com.pos.modelo.entidades.Usuario;
import com.pos.util.InicializadorBD;
import com.pos.util.Sesion;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class LoginController {

    @FXML private ImageView imgLogo;
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final GestorUsuarios gestorUsuarios = new GestorUsuarios();

    @FXML
    public void initialize() {
        cargarLogo();
    }

    private void cargarLogo() {
        URL logoPersonalizado = getClass().getResource("/imagenes/logo.png");
        if (logoPersonalizado != null) {
            imgLogo.setImage(new Image(logoPersonalizado.toExternalForm()));
            return;
        }
        File logoGenerado = new File(InicializadorBD.RUTA_LOGO);
        if (logoGenerado.exists()) {
            imgLogo.setImage(new Image(logoGenerado.toURI().toString()));
        }
    }

    @FXML
    public void iniciarSesion() {
        String user = txtUsuario.getText() == null ? "" : txtUsuario.getText().trim();
        String pass = txtPassword.getText() == null ? "" : txtPassword.getText().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Complete usuario y contrasena.");
            return;
        }

        Usuario autenticado = gestorUsuarios.autenticar(user, pass);
        if (autenticado == null) {
            lblError.setText("Usuario o contrasena incorrectos.");
            txtPassword.clear();
            return;
        }

        Sesion.iniciar(autenticado);
        MainApp.mostrarVentanaPrincipal();
    }
}