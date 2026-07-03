package com.paulquispe.clubatletismo.data.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.paulquispe.clubatletismo.data.model.AlertaControlEntity;
import com.paulquispe.clubatletismo.data.model.AthleteEntity;
import com.paulquispe.clubatletismo.data.model.AtletaEspecializacionEntity;
import com.paulquispe.clubatletismo.data.model.CategoriaEntity;
import com.paulquispe.clubatletismo.data.model.EspecializacionEntity;
import com.paulquispe.clubatletismo.data.model.PlanEntrenamientoEntity;
import com.paulquispe.clubatletismo.data.model.PlanillaContingenciaEntity;
import com.paulquispe.clubatletismo.data.model.RegistroFisicoEntity;
import com.paulquispe.clubatletismo.data.model.TiempoEntity;
import com.paulquispe.clubatletismo.data.model.UsuarioEntity;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "clubatletismo.db";
    private static final int DB_VERSION = 6;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(UsuarioEntity.SQL_CREATE);
        db.execSQL(CategoriaEntity.SQL_CREATE);
        db.execSQL(AthleteEntity.SQL_CREATE);
        db.execSQL(EspecializacionEntity.SQL_CREATE);
        db.execSQL(AtletaEspecializacionEntity.SQL_CREATE);
        db.execSQL(RegistroFisicoEntity.SQL_CREATE);
        db.execSQL(TiempoEntity.SQL_CREATE);
        db.execSQL(AlertaControlEntity.SQL_CREATE);
        db.execSQL(PlanillaContingenciaEntity.SQL_CREATE);
        db.execSQL(PlanEntrenamientoEntity.SQL_CREATE);

        insertSeedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(PlanEntrenamientoEntity.SQL_CREATE);
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + PlanillaContingenciaEntity.TABLE +
                    " ADD COLUMN " + PlanillaContingenciaEntity.COL_ATLETA_ID +
                    " INTEGER REFERENCES " + AthleteEntity.TABLE + "(" + AthleteEntity.COL_ID + ")");
        }
        if (oldVersion < 4) {
            db.execSQL("CREATE TABLE usuarios_v2 (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "correo TEXT UNIQUE NOT NULL, " +
                    "contrasena_hash TEXT NOT NULL, " +
                    "nombre_completo TEXT NOT NULL, " +
                    "fecha_creacion TEXT DEFAULT CURRENT_TIMESTAMP" +
                    ")");
            db.execSQL("INSERT INTO usuarios_v2 (id, correo, contrasena_hash, nombre_completo, fecha_creacion) " +
                    "SELECT id, correo, contrasena_hash, nombre_completo, fecha_creacion FROM usuarios");
            db.execSQL("DROP TABLE usuarios");
            db.execSQL("ALTER TABLE usuarios_v2 RENAME TO usuarios");
        }
        if (oldVersion < 5) {
            try {
                db.execSQL("ALTER TABLE " + AlertaControlEntity.TABLE + " DROP COLUMN competencia_id");
            } catch (Exception ignored) {
            }
            db.execSQL("INSERT OR IGNORE INTO " + EspecializacionEntity.TABLE + " (nombre, tipo) VALUES " +
                    "('100m Vallas', 'Velocidad'), " +
                    "('110m Vallas', 'Velocidad'), " +
                    "('400m Vallas', 'Velocidad'), " +
                    "('Lanzamiento de Disco', 'Potencia'), " +
                    "('Lanzamiento de Jabalina', 'Potencia'), " +
                    "('Lanzamiento de Martillo', 'Potencia'), " +
                    "('800m', 'Medio Fondo'), " +
                    "('1500m', 'Medio Fondo'), " +
                    "('3000m', 'Fondo'), " +
                    "('5000m', 'Fondo'), " +
                    "('10000m', 'Fondo')");
        }
        if (oldVersion < 6) {
            db.execSQL("CREATE TABLE especializaciones_v2 (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "nombre TEXT NOT NULL, " +
                    "tipo TEXT NOT NULL CHECK(tipo IN ('Velocidad','Potencia','Medio Fondo','Fondo'))" +
                    ")");
            db.execSQL("INSERT INTO especializaciones_v2 (id, nombre, tipo) " +
                    "SELECT id, nombre, tipo FROM " + EspecializacionEntity.TABLE);
            db.execSQL("INSERT OR IGNORE INTO especializaciones_v2 (nombre, tipo) VALUES " +
                    "('800m', 'Medio Fondo'), " +
                    "('1500m', 'Medio Fondo'), " +
                    "('3000m', 'Fondo'), " +
                    "('5000m', 'Fondo'), " +
                    "('10000m', 'Fondo')");
            db.execSQL("DROP TABLE " + EspecializacionEntity.TABLE);
            db.execSQL("ALTER TABLE especializaciones_v2 RENAME TO " + EspecializacionEntity.TABLE);
        }
    }

    private void insertSeedData(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + CategoriaEntity.TABLE + " (nombre, edad_min, edad_max) VALUES " +
                "('Pre-Infantil', 6, 10), " +
                "('Menores', 11, 15), " +
                "('Juvenil', 15, 17), " +
                "('Mayores', 18, 34) ");


        db.execSQL("INSERT INTO " + EspecializacionEntity.TABLE + " (nombre, tipo) VALUES " +
                "('100m Planos', 'Velocidad'), " +
                "('200m Planos', 'Velocidad'), " +
                "('400m Planos', 'Velocidad'), " +
                "('100m Vallas', 'Velocidad'), " +
                "('110m Vallas', 'Velocidad'), " +
                "('400m Vallas', 'Velocidad'), " +
                "('Salto de Longitud', 'Potencia'), " +
                "('Salto de Altura', 'Potencia'), " +
                "('Lanzamiento de Bala', 'Potencia'), " +
                "('Lanzamiento de Disco', 'Potencia'), " +
                "('Lanzamiento de Jabalina', 'Potencia'), " +
                "('Lanzamiento de Martillo', 'Potencia'), " +
                "('800m', 'Medio Fondo'), " +
                "('1500m', 'Medio Fondo'), " +
                "('3000m', 'Fondo'), " +
                "('5000m', 'Fondo'), " +
                "('10000m', 'Fondo')");

        db.execSQL("INSERT INTO " + UsuarioEntity.TABLE + " (correo, contrasena_hash, nombre_completo) VALUES " +
                "('entrenador@club.com', 'ent123', 'Entrenador Principal'), " +
                "('paulquispechoque2018@gmail.com', '73149825', 'Manuel Paul Quispe Choque')");
    }
}
