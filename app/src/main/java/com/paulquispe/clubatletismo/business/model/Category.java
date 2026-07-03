package com.paulquispe.clubatletismo.business.model;

public class Category {

    private int id;
    private String nombre;
    private int edadMin;
    private int edadMax;

    public Category() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdadMin() { return edadMin; }
    public void setEdadMin(int edadMin) { this.edadMin = edadMin; }
    public int getEdadMax() { return edadMax; }
    public void setEdadMax(int edadMax) { this.edadMax = edadMax; }
}
