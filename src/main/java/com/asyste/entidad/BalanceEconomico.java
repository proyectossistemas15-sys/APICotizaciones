package com.asyste.entidad;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BalanceEconomico {
    private int balanceID;
    private String cotizacionNo;
    private BigDecimal montoTotal;
    private LocalDate fechaRegistro;

    // Getters y setters
    public int getBalanceID() { return balanceID; }
    public void setBalanceID(int balanceID) { this.balanceID = balanceID; }

    public String getCotizacionNo() { return cotizacionNo; }
    public void setCotizacionNo(String cotizacionNo) { this.cotizacionNo = cotizacionNo; }

    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
