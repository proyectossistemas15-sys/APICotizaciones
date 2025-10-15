package com.asyste.entidad;

public class Respuesta {
    private String codigo;
    private String descripcion;
     private Usuario usuario;
     private String rol;

     public String getRol() {
         return this.rol;
     }

     public void setRol(String rol) {
         this.rol = rol;
     }

    public Usuario getUsuario() {
        return this.usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
  

    public Respuesta() {}

    public Respuesta(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

   
}
