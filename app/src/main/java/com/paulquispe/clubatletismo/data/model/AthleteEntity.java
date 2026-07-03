package com.paulquispe.clubatletismo.data.model;

public class AthleteEntity {

    public static final String TABLE = "atletas";
    public static final String COL_ID = "id";
    public static final String COL_USUARIO_ID = "usuario_id";
    public static final String COL_DOCUMENTO = "documento";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_EDAD = "edad";
    public static final String COL_PESO_INICIAL_KG = "peso_inicial_kg";
    public static final String COL_ESTATURA_INICIAL_M = "estatura_inicial_m";
    public static final String COL_TELEFONO_EMERGENCIA = "telefono_emergencia";
    public static final String COL_PERMISO_ADJUNTO_PATH = "permiso_adjunto_path";
    public static final String COL_CATEGORIA_ID = "categoria_id";
    public static final String COL_INVITACION_CATEGORIA_MAYOR = "invitacion_categoria_mayor";
    public static final String COL_FECHA_INSCRIPCION = "fecha_inscripcion";

    public static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_USUARIO_ID + " INTEGER REFERENCES " + UsuarioEntity.TABLE + "(" + UsuarioEntity.COL_ID + "), " +
                    COL_DOCUMENTO + " TEXT UNIQUE NOT NULL, " +
                    COL_NOMBRE + " TEXT NOT NULL, " +
                    COL_EDAD + " INTEGER NOT NULL, " +
                    COL_PESO_INICIAL_KG + " REAL, " +
                    COL_ESTATURA_INICIAL_M + " REAL, " +
                    COL_TELEFONO_EMERGENCIA + " TEXT, " +
                    COL_PERMISO_ADJUNTO_PATH + " TEXT, " +
                    COL_CATEGORIA_ID + " INTEGER REFERENCES " + CategoriaEntity.TABLE + "(" + CategoriaEntity.COL_ID + "), " +
                    COL_INVITACION_CATEGORIA_MAYOR + " INTEGER DEFAULT 0, " +
                    COL_FECHA_INSCRIPCION + " TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")";

    private int id;
    private Integer usuarioId;
    private String documento;
    private String nombre;
    private int edad;
    private Double pesoInicialKg;
    private Double estaturaInicialM;
    private String telefonoEmergencia;
    private String permisoAdjuntoPath;
    private Integer categoriaId;
    private boolean invitacionCategoriaMayor;
    private String fechaInscripcion;

    public AthleteEntity() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public Double getPesoInicialKg() { return pesoInicialKg; }
    public void setPesoInicialKg(Double pesoInicialKg) { this.pesoInicialKg = pesoInicialKg; }
    public Double getEstaturaInicialM() { return estaturaInicialM; }
    public void setEstaturaInicialM(Double estaturaInicialM) { this.estaturaInicialM = estaturaInicialM; }
    public String getTelefonoEmergencia() { return telefonoEmergencia; }
    public void setTelefonoEmergencia(String telefonoEmergencia) { this.telefonoEmergencia = telefonoEmergencia; }
    public String getPermisoAdjuntoPath() { return permisoAdjuntoPath; }
    public void setPermisoAdjuntoPath(String permisoAdjuntoPath) { this.permisoAdjuntoPath = permisoAdjuntoPath; }
    public Integer getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Integer categoriaId) { this.categoriaId = categoriaId; }
    public boolean isInvitacionCategoriaMayor() { return invitacionCategoriaMayor; }
    public void setInvitacionCategoriaMayor(boolean invitacionCategoriaMayor) { this.invitacionCategoriaMayor = invitacionCategoriaMayor; }
    public String getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(String fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }
}
