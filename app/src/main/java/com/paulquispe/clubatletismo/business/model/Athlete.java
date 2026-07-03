package com.paulquispe.clubatletismo.business.model;

public class Athlete {

    private int id;
    private Integer usuarioId;
    private String documento;
    private String nombre;
    private int edad;
    private double pesoInicialKg;
    private double estaturaInicialM;
    private String telefonoEmergencia;
    private String permisoAdjuntoPath;
    private String categoriaNombre;
    private boolean invitacionCategoriaMayor;
    private String fechaInscripcion;

    public Athlete() {
    }

    public double getIMC() {
        if (estaturaInicialM <= 0) return 0;
        return pesoInicialKg / (estaturaInicialM * estaturaInicialM);
    }

    public boolean esMenorDeEdad() {
        return edad < 18;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public double getPesoInicialKg() { return pesoInicialKg; }
    public void setPesoInicialKg(double pesoInicialKg) { this.pesoInicialKg = pesoInicialKg; }
    public double getEstaturaInicialM() { return estaturaInicialM; }
    public void setEstaturaInicialM(double estaturaInicialM) { this.estaturaInicialM = estaturaInicialM; }
    public String getTelefonoEmergencia() { return telefonoEmergencia; }
    public void setTelefonoEmergencia(String telefonoEmergencia) { this.telefonoEmergencia = telefonoEmergencia; }
    public String getPermisoAdjuntoPath() { return permisoAdjuntoPath; }
    public void setPermisoAdjuntoPath(String permisoAdjuntoPath) { this.permisoAdjuntoPath = permisoAdjuntoPath; }
    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }
    public boolean isInvitacionCategoriaMayor() { return invitacionCategoriaMayor; }
    public void setInvitacionCategoriaMayor(boolean invitacionCategoriaMayor) { this.invitacionCategoriaMayor = invitacionCategoriaMayor; }
    public String getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(String fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }
}
