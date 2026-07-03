package com.paulquispe.clubatletismo.data.model;

public class AtletaEspecializacionEntity {

    public static final String TABLE = "atleta_especializacion";
    public static final String COL_ATLETA_ID = "atleta_id";
    public static final String COL_ESPECIALIZACION_ID = "especializacion_id";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ATLETA_ID + " INTEGER REFERENCES " + AthleteEntity.TABLE + "(" + AthleteEntity.COL_ID + ") ON DELETE CASCADE, " +
                    COL_ESPECIALIZACION_ID + " INTEGER REFERENCES " + EspecializacionEntity.TABLE + "(" + EspecializacionEntity.COL_ID + ") ON DELETE CASCADE, " +
                    "PRIMARY KEY (" + COL_ATLETA_ID + ", " + COL_ESPECIALIZACION_ID + ")" +
                    ")";

    private int atletaId;
    private int especializacionId;

    public AtletaEspecializacionEntity() {
    }

    public AtletaEspecializacionEntity(int atletaId, int especializacionId) {
        this.atletaId = atletaId;
        this.especializacionId = especializacionId;
    }

    public int getAtletaId() { return atletaId; }
    public void setAtletaId(int atletaId) { this.atletaId = atletaId; }
    public int getEspecializacionId() { return especializacionId; }
    public void setEspecializacionId(int especializacionId) { this.especializacionId = especializacionId; }
}
