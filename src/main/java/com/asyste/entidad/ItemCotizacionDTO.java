package com.asyste.entidad;

import java.math.BigDecimal;

public  class ItemCotizacionDTO {
    private Integer servicioID; // FK a Servicio, puede ser null
    private int cantidad;
    private BigDecimal precioUnitario;
    private String descripcion; // descripción libre del ítem
    private BigDecimal totalItem;
    private String nombreServicio;

    private String descripcionServicio;
    private String incluye;
    private String Clausula;

 // Nuevos campos
  private String imagenAntes;
 private String imagenDespues;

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

    
    public String getClausula() {
        return this.Clausula;
    }

    public void setClausula(String Clausula) {
        this.Clausula = Clausula;
    }


    public String getDescripcionServicio() {
        return this.descripcionServicio;
    }

    public void setDescripcionServicio(String descripcionServicio) {
        this.descripcionServicio = descripcionServicio;
    }

    public String getIncluye() {
        return this.incluye;
    }

    public void setIncluye(String incluye) {
        this.incluye = incluye;
    }

    public String getNombreServicio() {
        return this.nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

   

    public Integer getServicioID() {
        return this.servicioID;
    }

    public void setServicioID(Integer servicioID) {
        this.servicioID = servicioID;
    }

    public int getCantidad() {
        return this.cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return this.precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getTotalItem() {
        return this.totalItem;
    }

    public void setTotalItem(BigDecimal totalItem) {
        this.totalItem = totalItem;
    }


  

}
