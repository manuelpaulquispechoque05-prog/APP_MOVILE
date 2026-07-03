package com.paulquispe.clubatletismo.business.model;

public class Specialization {

    private int id;
    private String nombre;
    private String tipo;

    public Specialization() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
