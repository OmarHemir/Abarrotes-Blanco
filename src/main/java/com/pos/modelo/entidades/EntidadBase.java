package com.pos.modelo.entidades;

import java.util.Objects;

public abstract class EntidadBase {
    protected int id;
    protected boolean activo;

    public EntidadBase() {
        this.activo = true;
    }

    public EntidadBase(int id, boolean activo) {
        this.id = id;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public abstract String getResumen();

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        EntidadBase other = (EntidadBase) obj;
        return id == other.id;
    }
}