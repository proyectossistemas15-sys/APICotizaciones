package com.asyste.entidad;

import java.util.List;

public class Usuario {
    private int usuarioID;
    private String nombre;
    private String telefono;
    private String correo;
    private int rolID;
    private String puesto;
    private String usuario;      // login
    private String password;     // <-- agregar
    private String rolNombre;
    private List<String> permisos;

    public Usuario() {}

    public Usuario(int usuarioID, String nombre, String telefono, String correo,
                   int rolID, String puesto, String usuario, String password,
                   String rolNombre, List<String> permisos) {
        this.usuarioID = usuarioID;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.rolID = rolID;
        this.puesto = puesto;
        this.usuario = usuario;
        this.password = password;
        this.rolNombre = rolNombre;
        this.permisos = permisos;
    }

    // Getters y setters
    public int getUsuarioID() { return usuarioID; }
    public void setUsuarioID(int usuarioID) { this.usuarioID = usuarioID; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public int getRolID() { return rolID; }
    public void setRolID(int rolID) { this.rolID = rolID; }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) { this.puesto = puesto; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getPassword() { return password; }      // <-- agregar
    public void setPassword(String password) { this.password = password; }  // <-- agregar

    public String getRolNombre() { return rolNombre; }
    public void setRolNombre(String RolNombre) { this.rolNombre = RolNombre; }

    public List<String> getPermisos() { return permisos; }
    public void setPermisos(List<String> permisos) { this.permisos = permisos; }
}
