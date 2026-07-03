package com.paulquispe.clubatletismo.data.model;

public class RegistroFisicoEntity {

    public static final String TABLE = "registros_fisicos";
    public static final String COL_ID = "id";
    public static final String COL_ATLETA_ID = "atleta_id";
    public static final String COL_PESO_KG = "peso_kg";
    public static final String COL_ESTATURA_M = "estatura_m";
    public static final String COL_FECHA_REGISTRO = "fecha_registro";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_ATLETA_ID + " INTEGER NOT NULL REFERENCES " + AthleteEntity.TABLE + "(" + AthleteEntity.COL_ID + "), " +
                    COL_PESO_KG + " REAL NOT NULL, " +
                    COL_ESTATURA_M + " REAL, " +
                    COL_FECHA_REGISTRO + " TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")";

    private int id;
    private int atletaId;
    private double pesoKg;
    private Double estaturaM;
    private String fechaRegistro;

    public RegistroFisicoEntity() {
    }

    public RegistroFisicoEntity(int atletaId, double pesoKg, Double estaturaM) {
        this.atletaId = atletaId;
        this.pesoKg = pesoKg;
        this.estaturaM = estaturaM;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAtletaId() { return atletaId; }
    public void setAtletaId(int atletaId) { this.atletaId = atletaId; }
    public double getPesoKg() { return pesoKg; }
    public void setPesoKg(double pesoKg) { this.pesoKg = pesoKg; }
    public Double getEstaturaM() { return estaturaM; }
    public void setEstaturaM(Double estaturaM) { this.estaturaM = estaturaM; }
    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
