package com.asyste.entidad;

import java.time.LocalDate;
import java.util.List;

public class Cotizacion {

    private String cotizacionNo;
    private int clienteID;
    private Integer validezDias;
    private int usuarioID;
    private String estado;
    private String asesor;
    private String telefono;
    private String correo;
    private LocalDate fechaInicio;
    private String aspectosConsiderar;
    private int cantidad;
    private double costoUnitario;
    private String nit;
    private String descripcion;
    private String imagenAntes;
    private String imagenDespues;

   


    // Listas relacionadas
    private List<ItemCotizacionDTO> items;
    private List<CondicionServicio> condiciones;
    private Integer plantillaID;


    // Getters y Setters

    public String getCotizacionNo() {
        return cotizacionNo;
    }

    public void setCotizacionNo(String cotizacionNo) {
        this.cotizacionNo = cotizacionNo;
    }

    public int getClienteID() {
        return clienteID;
    }

    public void setClienteID(int clienteID) {
        this.clienteID = clienteID;
    }

    public Integer getValidezDias() {
        return validezDias;
    }

    public void setValidezDias(Integer validezDias) {
        this.validezDias = validezDias;
    }

    public int getUsuarioID() {
        return usuarioID;
    }

    public void setUsuarioID(int usuarioID) {
        this.usuarioID = usuarioID;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getAsesor() {
        return asesor;
    }

    public void setAsesor(String asesor) {
        this.asesor = asesor;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getAspectosConsiderar() {
        return aspectosConsiderar;
    }

    public void setAspectosConsiderar(String aspectosConsiderar) {
        this.aspectosConsiderar = aspectosConsiderar;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(double costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public List<ItemCotizacionDTO> getItems() {
        return items;
    }

    public void setItems(List<ItemCotizacionDTO> items) {
        this.items = items;
    }

    public List<CondicionServicio> getCondiciones() {
        return condiciones;
    }

    public void setCondiciones(List<CondicionServicio> condiciones) {
        this.condiciones = condiciones;
    }

    public Integer getPlantillaID() {
        return plantillaID;
    }

    public void setPlantillaID(Integer plantillaID) {
        this.plantillaID = plantillaID;
    }
     public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagenAntes() {
        return this.imagenAntes;
    }

    public void setImagenAntes(String imagenAntes) {
        this.imagenAntes = imagenAntes;
    }

    public String getImagenDespues() {
        return this.imagenDespues;
    }

    public void setImagenDespues(String imagenDespues) {
        this.imagenDespues = imagenDespues;
    }
}
