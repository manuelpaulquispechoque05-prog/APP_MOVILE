package com.paulquispe.clubatletismo.data.model;

public class TiempoEntity {

    public static final String TABLE = "tiempos";
    public static final String COL_ID = "id";
    public static final String COL_ATLETA_ID = "atleta_id";
    public static final String COL_PRUEBA = "prueba";
    public static final String COL_TIEMPO_MILLIS = "tiempo_millis";
    public static final String COL_CARRIL = "carril";
    public static final String COL_ES_TOP = "es_top";
    public static final String COL_FECHA_REGISTRO = "fecha_registro";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_ATLETA_ID + " INTEGER REFERENCES " + AthleteEntity.TABLE + "(" + AthleteEntity.COL_ID + "), " +
                    COL_PRUEBA + " TEXT NOT NULL, " +
                    COL_TIEMPO_MILLIS + " INTEGER NOT NULL, " +
                    COL_CARRIL + " INTEGER DEFAULT 1, " +
                    COL_ES_TOP + " INTEGER DEFAULT 0, " +
                    COL_FECHA_REGISTRO + " TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")";

    private int id;
    private Integer atletaId;
    private String prueba;
    private long tiempoMillis;
    private int carril;
    private boolean esTop;
    private String fechaRegistro;

    public TiempoEntity() {
    }

    public TiempoEntity(Integer atletaId, String prueba, long tiempoMillis, int carril) {
        this.atletaId = atletaId;
        this.prueba = prueba;
        this.tiempoMillis = tiempoMillis;
        this.carril = carril;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getAtletaId() { return atletaId; }
    public void setAtletaId(Integer atletaId) { this.atletaId = atletaId; }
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
