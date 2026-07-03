package com.paulquispe.clubatletismo.data.model;

public class CategoriaEntity {

    public static final String TABLE = "categorias";
    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_EDAD_MIN = "edad_min";
    public static final String COL_EDAD_MAX = "edad_max";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NOMBRE + " TEXT NOT NULL, " +
                    COL_EDAD_MIN + " INTEGER NOT NULL, " +
                    COL_EDAD_MAX + " INTEGER NOT NULL" +
                    ")";

    private int id;
    private String nombre;
    private int edadMin;
    private int edadMax;

    public CategoriaEntity() {
    }

    public CategoriaEntity(int id, String nombre, int edadMin, int edadMax) {
        this.id = id;
        this.nombre = nombre;
        this.edadMin = edadMin;
        this.edadMax = edadMax;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdadMin() { return edadMin; }
    public void setEdadMin(int edadMin) { this.edadMin = edadMin; }
    public int getEdadMax() { return edadMax; }
    public void setEdadMax(int edadMax) { this.edadMax = edadMax; }
}
