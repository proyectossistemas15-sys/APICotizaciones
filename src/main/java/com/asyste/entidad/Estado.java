package com.asyste.entidad;

public class Estado {
    private int estadoId;
    private String nombre;

    public Estado() {}

    public Estado(int estadoId, String nombre) {
        this.estadoId = estadoId;
        this.nombre = nombre;
    }

    public int getEstadoId() {
        return estadoId;
    }

    public void setEstadoId(int estadoId) {
        this.estadoId = estadoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
}
