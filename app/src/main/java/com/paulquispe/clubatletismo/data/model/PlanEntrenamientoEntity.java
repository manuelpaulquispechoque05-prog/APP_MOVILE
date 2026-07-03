package com.paulquispe.clubatletismo.data.model;

public class PlanEntrenamientoEntity {

    public static final String TABLE = "planes_entrenamiento";
    public static final String COL_ID = "id";
    public static final String COL_ATLETA_ID = "atleta_id";
    public static final String COL_FECHA = "fecha";
    public static final String COL_HORA = "hora";
    public static final String COL_TIPO = "tipo";
    public static final String COL_OBSERVACIONES = "observaciones";
    public static final String COL_CREADO_POR = "creado_por";

    public static final String SQL_CREATE =
            "CREATE TABLE IF NOT EXISTS " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_ATLETA_ID + " INTEGER REFERENCES " + AthleteEntity.TABLE + "(" + AthleteEntity.COL_ID + "), " +
                    COL_FECHA + " TEXT NOT NULL, " +
                    COL_HORA + " TEXT NOT NULL, " +
                    COL_TIPO + " TEXT NOT NULL, " +
                    COL_OBSERVACIONES + " TEXT DEFAULT '', " +
                    COL_CREADO_POR + " INTEGER REFERENCES " + UsuarioEntity.TABLE + "(" + UsuarioEntity.COL_ID + ")" +
                    ")";

    private int id;
    private Integer atletaId;
    private String fecha;
    private String hora;
    private String tipo;
    private String observaciones;
    private Integer creadoPor;

    public PlanEntrenamientoEntity() {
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
}
