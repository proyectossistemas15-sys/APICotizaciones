package com.asyste.entidad;

import java.time.LocalDate;

public class Alerta {
    private int alertaID;
    private String cotizacionNo;
    private String mensaje;
    private LocalDate fechaAlerta;
    private boolean vencido; 

    public int getAlertaID() {
        return this.alertaID;
    }

    public void setAlertaID(int alertaID) {
        this.alertaID = alertaID;
    }

    public String getCotizacionNo() {
        return this.cotizacionNo;
    }

    public void setCotizacionNo(String cotizacionNo) {
        this.cotizacionNo = cotizacionNo;
    }

    public String getMensaje() {
        return this.mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public LocalDate getFechaAlerta() {
        return this.fechaAlerta;
    }

    public void setFechaAlerta(LocalDate fechaAlerta) {
		this.fechaAlerta = fechaAlerta;
	}
     public boolean isVencido() {
        return vencido;
    }

    public void setVencido(boolean vencido) {
        this.vencido = vencido;
    }
}
