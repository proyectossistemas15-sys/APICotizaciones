package com.asyste.entidad;

public class CredencialDTO {
    private String usuario;  // login
    private String password;

    public CredencialDTO() {}

    public CredencialDTO(String usuario, String password) {
        this.usuario = usuario;
        this.password = password;
    }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}