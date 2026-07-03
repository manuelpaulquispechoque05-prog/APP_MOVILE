package com.paulquispe.clubatletismo.business.model;

public class Alert {

    private int id;
    private int atletaId;
    private boolean atendida;

    public Alert() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAtletaId() { return atletaId; }
    public void setAtletaId(int atletaId) { this.atletaId = atletaId; }
    public boolean isAtendida() { return atendida; }
    public void setAtendida(boolean atendida) { this.atendida = atendida; }
}
