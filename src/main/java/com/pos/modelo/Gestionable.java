package com.pos.modelo;

import java.util.List;

public interface Gestionable<T> {
    List<T> listar();
    boolean agregar(T entidad);
    boolean actualizar(T entidad);
    boolean eliminarLogico(int id);
}