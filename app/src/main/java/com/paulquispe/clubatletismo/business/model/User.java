package com.paulquispe.clubatletismo.business.model;

public class User {

    private int id;
    private String correo;
    private String nombreCompleto;

    public User() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
}
