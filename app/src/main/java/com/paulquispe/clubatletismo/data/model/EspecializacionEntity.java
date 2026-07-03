package com.paulquispe.clubatletismo.data.model;

public class EspecializacionEntity {

    public static final String TABLE = "especializaciones";
    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_TIPO = "tipo";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NOMBRE + " TEXT NOT NULL, " +
                    COL_TIPO + " TEXT NOT NULL CHECK(" + COL_TIPO + " IN ('Velocidad','Potencia','Medio Fondo','Fondo'))" +
                    ")";

    private int id;
    private String nombre;
    private String tipo;

    public EspecializacionEntity() {
    }

    public EspecializacionEntity(int id, String nombre, String tipo) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
