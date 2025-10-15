package com.asyste.entidad;

public class CondicionServicio {

    private Integer condicionID;
    private Integer plantillaID;
    private int numero;
    private String descripcion;
     private boolean mostrar; 
     private String nombre;

   

    // Constructor sin-args (requerido por Jackson/JSON-B)
    public CondicionServicio() { }

    public CondicionServicio(Integer condicionID, Integer plantillaID, int numero, String descripcion, boolean mostrar,String nombre) {
        this.condicionID = condicionID;
        this.plantillaID = plantillaID;
        this.numero = numero;
        this.descripcion = descripcion;
        this.mostrar = mostrar;
        this.nombre = nombre;
    }

    public Integer getCondicionID() { return condicionID; }
    public void setCondicionID(Integer condicionID) { this.condicionID = condicionID; }

    public Integer getPlantillaID() { return plantillaID; }
    public void setPlantillaID(Integer plantillaID) { this.plantillaID = plantillaID; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    
    public boolean isMostrar() { return mostrar; }
    public void setMostrar(boolean mostrar) { this.mostrar = mostrar; }

      public String getNombre() {return this.nombre; }
     public void setNombre(String nombre) {this.nombre = nombre;}
}
