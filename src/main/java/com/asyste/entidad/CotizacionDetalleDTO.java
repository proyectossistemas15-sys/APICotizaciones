package com.asyste.entidad;

import java.time.LocalDate;
import java.util.List;

public class CotizacionDetalleDTO {
    //Cotización
    private String cotizacionNo;
    private String mensaje;
      private Integer plantillaID; 
    private LocalDate fecha;
    private Integer validezDias;

    private double Anticipo;
    private String imagenAntes;
    private String imagenDespues;

    // Cliente
    private String nombreCliente;
    private String empresa;
    private String nit;
    private String direccion;

    // Seguimiento
    private String estado;
    private LocalDate fechaSeguimiento;
    private String comentarios;

    // Detalle de ítems
    private int Cantidad;

    private String descripcion;
    private double costoUnitario;
    private double costoTotal;

    // Proyecto / asesor asignado
    private String asesor;
    private String telefono;
    private String correo;
    private LocalDate fechaInicio;

    // Otros
    private String aspectosConsiderar;

    // Items
    private List<ItemCotizacionDTO> items;

    // Alertas
    private List<Alerta> alertas;
     private List<CondicionServicio> condiciones;

     // Getter y Setter
     public int getCantidad() {
        return this.Cantidad;
    }

    public void setCantidad(int Cantidad) {
        this.Cantidad = Cantidad;
    }
    public List<CondicionServicio> getCondiciones() {
        return condiciones;
    }

    public void setCondiciones(List<CondicionServicio> condiciones) {
        this.condiciones = condiciones;
    }

    // ===== Getters y Setters =====
    

    public String getDescripcion() {
        return this.descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getCostoUnitario() {
        return this.costoUnitario;
    }
    public void setCostoUnitario(double costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public double getCostoTotal() {
        return this.costoTotal;
    }
    public void setCostoTotal(double costoTotal) {
        this.costoTotal = costoTotal;
    }

    public List<ItemCotizacionDTO> getItems() {
        return this.items;
    }
    public void setItems(List<ItemCotizacionDTO> items) {
        this.items = items;
    }

    public List<Alerta> getAlertas() {
        return this.alertas;
    }
    public void setAlertas(List<Alerta> alertas) {
        this.alertas = alertas;
    }

    public String getCotizacionNo() {
        return cotizacionNo;
    }
    public void setCotizacionNo(String cotizacionNo) {
        this.cotizacionNo = cotizacionNo;
    }

    public LocalDate getFecha() {
        return fecha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Integer getValidezDias() {
        return validezDias;
    }
    public void setValidezDias(Integer validezDias) {
        this.validezDias = validezDias;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }
    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getEmpresa() {
        return empresa;
    }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getNit() {
        return nit;
    }
    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFechaSeguimiento() {
        return fechaSeguimiento;
    }
    public void setFechaSeguimiento(LocalDate fechaSeguimiento) {
        this.fechaSeguimiento = fechaSeguimiento;
    }

    public String getComentarios() {   // corregido (antes era getcomentarios)
        return comentarios;
    }
    public void setComentarios(String comentariosSeguimiento) { // corregido
        this.comentarios = comentariosSeguimiento;
    }

    // ===== Nuevos campos =====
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
      public Integer getPlantillaID() {
        return this.plantillaID;
    }

    public void setPlantillaID(Integer plantillaID) {
        this.plantillaID = plantillaID;
    }
    public String getMensaje() {
        return mensaje;
    }
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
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
      public double getAnticipo() {
        return this.Anticipo;
    }

    public void setAnticipo(double Anticipo) {
        this.Anticipo = Anticipo;
    }
}
