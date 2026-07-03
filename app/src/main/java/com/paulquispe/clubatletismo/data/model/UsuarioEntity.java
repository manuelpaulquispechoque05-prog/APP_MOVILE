package com.paulquispe.clubatletismo.data.model;

public class UsuarioEntity {

    public static final String TABLE = "usuarios";
    public static final String COL_ID = "id";
    public static final String COL_CORREO = "correo";
    public static final String COL_CONTRASENA_HASH = "contrasena_hash";
    public static final String COL_NOMBRE_COMPLETO = "nombre_completo";
    public static final String COL_FECHA_CREACION = "fecha_creacion";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_CORREO + " TEXT UNIQUE NOT NULL, " +
                    COL_CONTRASENA_HASH + " TEXT NOT NULL, " +
                    COL_NOMBRE_COMPLETO + " TEXT NOT NULL, " +
                    COL_FECHA_CREACION + " TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")";

    private int id;
    private String correo;
    private String contrasenaHash;
    private String nombreCompleto;
    private String fechaCreacion;

    public UsuarioEntity() {
    }

    public UsuarioEntity(int id, String correo, String contrasenaHash, String nombreCompleto) {
        this.id = id;
        this.correo = correo;
        this.contrasenaHash = contrasenaHash;
        this.nombreCompleto = nombreCompleto;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getContrasenaHash() { return contrasenaHash; }
    public void setContrasenaHash(String contrasenaHash) { this.contrasenaHash = contrasenaHash; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
