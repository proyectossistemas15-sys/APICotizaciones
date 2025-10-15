package com.asyste.entidad;

import java.math.BigDecimal;
import java.util.List;

public class CotizacionModel {
    private int clienteID;
    private Integer validezDias;
    private Integer usuarioID;
    
    private List<ItemCotizacionDTO> items; 

    public int getClienteID() {
        return this.clienteID;
    }

    public void setClienteID(int clienteID) {
        this.clienteID = clienteID;
    }

    public Integer getValidezDias() {
        return this.validezDias;
    }

    public void setValidezDias(Integer validezDias) {
        this.validezDias = validezDias;
    }

    public Integer getUsuarioID() {
        return this.usuarioID;
    }

    public void setUsuarioID(Integer usuarioID) {
        this.usuarioID = usuarioID;
    }

    public List<ItemCotizacionDTO> getItems() {
        return this.items;
    }

    public void setItems(List<ItemCotizacionDTO> items) {
        this.items = items;
    }

    public  static  class ItemDTO {
        private int servicioID;
        private int cantidad;
        private BigDecimal precioUnitario;

        public int getServicioID() {
            return this.servicioID;
        }

        public void setServicioID(int servicioID) {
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

    }
}





