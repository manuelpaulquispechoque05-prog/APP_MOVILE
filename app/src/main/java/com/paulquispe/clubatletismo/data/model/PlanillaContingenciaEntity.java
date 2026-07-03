package com.paulquispe.clubatletismo.data.model;

public class PlanillaContingenciaEntity {

    public static final String TABLE = "planilla_contingencia";
    public static final String COL_ID = "id";
    public static final String COL_ATLETA_ID = "atleta_id";
    public static final String COL_ATLETA_NOMBRE = "atleta_nombre";
    public static final String COL_PRUEBA = "prueba";
    public static final String COL_TIEMPO_MANUAL = "tiempo_manual";
    public static final String COL_FECHA_REGISTRO = "fecha_registro";
    public static final String COL_SINCRONIZADO = "sincronizado";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_ATLETA_ID + " INTEGER REFERENCES " + AthleteEntity.TABLE + "(" + AthleteEntity.COL_ID + "), " +
                    COL_ATLETA_NOMBRE + " TEXT NOT NULL, " +
                    COL_PRUEBA + " TEXT NOT NULL, " +
                    COL_TIEMPO_MANUAL + " TEXT NOT NULL, " +
                    COL_FECHA_REGISTRO + " TEXT DEFAULT CURRENT_TIMESTAMP, " +
                    COL_SINCRONIZADO + " INTEGER DEFAULT 0" +
                    ")";

    private int id;
    private Integer atletaId;
    private String atletaNombre;
    private String prueba;
    private String tiempoManual;
    private String fechaRegistro;
    private boolean sincronizado;

    public PlanillaContingenciaEntity() {
    }

    public PlanillaContingenciaEntity(String atletaNombre, String prueba, String tiempoManual) {
        this.atletaNombre = atletaNombre;
        this.prueba = prueba;
        this.tiempoManual = tiempoManual;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getAtletaId() { return atletaId; }
    public void setAtletaId(Integer atletaId) { this.atletaId = atletaId; }
    public String getAtletaNombre() { return atletaNombre; }
    public void setAtletaNombre(String atletaNombre) { this.atletaNombre = atletaNombre; }
    public String getPrueba() { return prueba; }
    public void setPrueba(String prueba) { this.prueba = prueba; }
    public String getTiempoManual() { return tiempoManual; }
    public void setTiempoManual(String tiempoManual) { this.tiempoManual = tiempoManual; }
    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public boolean isSincronizado() { return sincronizado; }
    public void setSincronizado(boolean sincronizado) { this.sincronizado = sincronizado; }
}
