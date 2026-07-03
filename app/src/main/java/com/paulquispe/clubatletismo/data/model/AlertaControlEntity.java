package com.paulquispe.clubatletismo.data.model;

public class AlertaControlEntity {

    public static final String TABLE = "alertas_control";
    public static final String COL_ID = "id";
    public static final String COL_ATLETA_ID = "atleta_id";
    public static final String COL_ATENDIDA = "atendida";
    public static final String COL_FECHA_CREACION = "fecha_creacion";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_ATLETA_ID + " INTEGER NOT NULL REFERENCES " + AthleteEntity.TABLE + "(" + AthleteEntity.COL_ID + "), " +
                    COL_ATENDIDA + " INTEGER DEFAULT 0, " +
                    COL_FECHA_CREACION + " TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")";

    private int id;
    private int atletaId;
    private boolean atendida;
    private String fechaCreacion;

    public AlertaControlEntity() {
    }

    public AlertaControlEntity(int atletaId) {
        this.atletaId = atletaId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAtletaId() { return atletaId; }
    public void setAtletaId(int atletaId) { this.atletaId = atletaId; }
    public boolean isAtendida() { return atendida; }
    public void setAtendida(boolean atendida) { this.atendida = atendida; }
    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
