package com.paulquispe.clubatletismo.business.model;

public class TimeRecord {

    private int id;
    private int atletaId;
    private String prueba;
    private long tiempoMillis;
    private int carril;
    private boolean esTop;
    private String fechaRegistro;

    public TimeRecord() {
    }

    public String formatTime() {
        long totalMillis = tiempoMillis;
        long minutes = totalMillis / 60000;
        long seconds = (totalMillis % 60000) / 1000;
        long millis = totalMillis % 1000;
        return String.format("%02d:%02d.%02d", minutes, seconds, millis / 10);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAtletaId() { return atletaId; }
    public void setAtletaId(int atletaId) { this.atletaId = atletaId; }
    public String getPrueba() { return prueba; }
    public void setPrueba(String prueba) { this.prueba = prueba; }
    public long getTiempoMillis() { return tiempoMillis; }
    public void setTiempoMillis(long tiempoMillis) { this.tiempoMillis = tiempoMillis; }
    public int getCarril() { return carril; }
    public void setCarril(int carril) { this.carril = carril; }
    public boolean isEsTop() { return esTop; }
    public void setEsTop(boolean esTop) { this.esTop = esTop; }
    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
