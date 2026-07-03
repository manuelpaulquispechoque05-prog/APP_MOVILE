package com.paulquispe.clubatletismo.business.model;

public class PlanillaRow {

    private int id;
    private int atletaId;
    private String atletaNombre;
    private String prueba;
    private String tiempoManual;
    private boolean sincronizado;
    private String fechaRegistro;

    public PlanillaRow() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAtletaId() { return atletaId; }
    public void setAtletaId(int atletaId) { this.atletaId = atletaId; }
    public String getAtletaNombre() { return atletaNombre; }
    public void setAtletaNombre(String atletaNombre) { this.atletaNombre = atletaNombre; }
    public String getPrueba() { return prueba; }
    public void setPrueba(String prueba) { this.prueba = prueba; }
    public String getTiempoManual() { return tiempoManual; }
    public void setTiempoManual(String tiempoManual) { this.tiempoManual = tiempoManual; }
    public boolean isSincronizado() { return sincronizado; }
    public void setSincronizado(boolean sincronizado) { this.sincronizado = sincronizado; }
    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
