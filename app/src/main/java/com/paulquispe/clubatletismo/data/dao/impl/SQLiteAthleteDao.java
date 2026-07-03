package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.AthleteDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.AthleteEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLiteAthleteDao implements AthleteDao {

    private final DatabaseManager dbManager;

    public SQLiteAthleteDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(AthleteEntity entity) {
        return dbManager.getWritableDb().insert(AthleteEntity.TABLE, null, toValues(entity));
    }

    @Override
    public AthleteEntity findById(int id) {
        Cursor c = dbManager.getReadableDb().query(AthleteEntity.TABLE, null,
                AthleteEntity.COL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        AthleteEntity e = null;
        if (c.moveToFirst()) {
            e = fromCursor(c);
        }
        c.close();
        return e;
    }

    @Override
    public AthleteEntity findByUsuarioId(int usuarioId) {
        Cursor c = dbManager.getReadableDb().query(AthleteEntity.TABLE, null,
                AthleteEntity.COL_USUARIO_ID + "=?", new String[]{String.valueOf(usuarioId)},
                null, null, null);
        AthleteEntity e = null;
        if (c.moveToFirst()) {
            e = fromCursor(c);
        }
        c.close();
        return e;
    }

    @Override
    public AthleteEntity findByDocumento(String documento) {
        Cursor c = dbManager.getReadableDb().query(AthleteEntity.TABLE, null,
                AthleteEntity.COL_DOCUMENTO + "=?", new String[]{documento},
                null, null, null);
        AthleteEntity e = null;
        if (c.moveToFirst()) {
            e = fromCursor(c);
        }
        c.close();
        return e;
    }

    @Override
    public List<AthleteEntity> findAll() {
        List<AthleteEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(AthleteEntity.TABLE, null,
                null, null, null, null, AthleteEntity.COL_NOMBRE + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<AthleteEntity> searchByDocumento(String query) {
        List<AthleteEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(AthleteEntity.TABLE, null,
                AthleteEntity.COL_DOCUMENTO + " LIKE ?", new String[]{"%" + query + "%"},
                null, null, AthleteEntity.COL_NOMBRE + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<AthleteEntity> findByCategoriaId(int categoriaId) {
        List<AthleteEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(AthleteEntity.TABLE, null,
                AthleteEntity.COL_CATEGORIA_ID + "=?", new String[]{String.valueOf(categoriaId)},
                null, null, AthleteEntity.COL_NOMBRE + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<AthleteEntity> searchByNombre(String prefix) {
        List<AthleteEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(AthleteEntity.TABLE, null,
                AthleteEntity.COL_NOMBRE + " LIKE ?", new String[]{prefix + "%"},
                null, null, AthleteEntity.COL_NOMBRE + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public int update(AthleteEntity entity) {
        return dbManager.getWritableDb().update(AthleteEntity.TABLE, toValues(entity),
                AthleteEntity.COL_ID + "=?", new String[]{String.valueOf(entity.getId())});
    }

    @Override
    public int delete(int id) {
        return dbManager.getWritableDb().delete(AthleteEntity.TABLE,
                AthleteEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    private ContentValues toValues(AthleteEntity e) {
        ContentValues v = new ContentValues();
        v.put(AthleteEntity.COL_USUARIO_ID, e.getUsuarioId());
        v.put(AthleteEntity.COL_DOCUMENTO, e.getDocumento());
        v.put(AthleteEntity.COL_NOMBRE, e.getNombre());
        v.put(AthleteEntity.COL_EDAD, e.getEdad());
        v.put(AthleteEntity.COL_PESO_INICIAL_KG, e.getPesoInicialKg());
        v.put(AthleteEntity.COL_ESTATURA_INICIAL_M, e.getEstaturaInicialM());
        v.put(AthleteEntity.COL_TELEFONO_EMERGENCIA, e.getTelefonoEmergencia());
        v.put(AthleteEntity.COL_PERMISO_ADJUNTO_PATH, e.getPermisoAdjuntoPath());
        v.put(AthleteEntity.COL_CATEGORIA_ID, e.getCategoriaId());
        v.put(AthleteEntity.COL_INVITACION_CATEGORIA_MAYOR, e.isInvitacionCategoriaMayor() ? 1 : 0);
        return v;
    }

    private AthleteEntity fromCursor(Cursor c) {
        AthleteEntity e = new AthleteEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(AthleteEntity.COL_ID)));
        if (!c.isNull(c.getColumnIndexOrThrow(AthleteEntity.COL_USUARIO_ID))) {
            e.setUsuarioId(c.getInt(c.getColumnIndexOrThrow(AthleteEntity.COL_USUARIO_ID)));
        }
        e.setDocumento(c.getString(c.getColumnIndexOrThrow(AthleteEntity.COL_DOCUMENTO)));
        e.setNombre(c.getString(c.getColumnIndexOrThrow(AthleteEntity.COL_NOMBRE)));
        e.setEdad(c.getInt(c.getColumnIndexOrThrow(AthleteEntity.COL_EDAD)));
        if (!c.isNull(c.getColumnIndexOrThrow(AthleteEntity.COL_PESO_INICIAL_KG))) {
            e.setPesoInicialKg(c.getDouble(c.getColumnIndexOrThrow(AthleteEntity.COL_PESO_INICIAL_KG)));
        }
        if (!c.isNull(c.getColumnIndexOrThrow(AthleteEntity.COL_ESTATURA_INICIAL_M))) {
            e.setEstaturaInicialM(c.getDouble(c.getColumnIndexOrThrow(AthleteEntity.COL_ESTATURA_INICIAL_M)));
        }
        e.setTelefonoEmergencia(c.getString(c.getColumnIndexOrThrow(AthleteEntity.COL_TELEFONO_EMERGENCIA)));
        e.setPermisoAdjuntoPath(c.getString(c.getColumnIndexOrThrow(AthleteEntity.COL_PERMISO_ADJUNTO_PATH)));
        if (!c.isNull(c.getColumnIndexOrThrow(AthleteEntity.COL_CATEGORIA_ID))) {
            e.setCategoriaId(c.getInt(c.getColumnIndexOrThrow(AthleteEntity.COL_CATEGORIA_ID)));
        }
        e.setInvitacionCategoriaMayor(c.getInt(c.getColumnIndexOrThrow(AthleteEntity.COL_INVITACION_CATEGORIA_MAYOR)) == 1);
        e.setFechaInscripcion(c.getString(c.getColumnIndexOrThrow(AthleteEntity.COL_FECHA_INSCRIPCION)));
        return e;
    }
}
