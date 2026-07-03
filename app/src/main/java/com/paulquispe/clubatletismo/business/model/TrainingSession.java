package com.paulquispe.clubatletismo.business.model;

public class TrainingSession {

    private int id;
    private Integer atletaId;
    private String fecha;
    private String hora;
    private String tipo;
    private String observaciones;
    private Integer creadoPor;
    private String atletaNombre;

    public TrainingSession() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getAtletaId() { return atletaId; }
    public void setAtletaId(Integer atletaId) { this.atletaId = atletaId; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }
    public String getAtletaNombre() { return atletaNombre; }
    public void setAtletaNombre(String atletaNombre) { this.atletaNombre = atletaNombre; }
}
