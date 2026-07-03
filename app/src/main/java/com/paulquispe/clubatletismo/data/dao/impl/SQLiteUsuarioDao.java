package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.UsuarioDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.UsuarioEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLiteUsuarioDao implements UsuarioDao {

    private final DatabaseManager dbManager;

    public SQLiteUsuarioDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(UsuarioEntity usuario) {
        ContentValues values = new ContentValues();
        values.put(UsuarioEntity.COL_CORREO, usuario.getCorreo());
        values.put(UsuarioEntity.COL_CONTRASENA_HASH, usuario.getContrasenaHash());
        values.put(UsuarioEntity.COL_NOMBRE_COMPLETO, usuario.getNombreCompleto());
        return dbManager.getWritableDb().insert(UsuarioEntity.TABLE, null, values);
    }

    @Override
    public UsuarioEntity findById(int id) {
        Cursor c = dbManager.getReadableDb().query(UsuarioEntity.TABLE, null,
                UsuarioEntity.COL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        UsuarioEntity entity = null;
        if (c.moveToFirst()) {
            entity = fromCursor(c);
        }
        c.close();
        return entity;
    }

    @Override
    public UsuarioEntity findByCorreo(String correo) {
        Cursor c = dbManager.getReadableDb().query(UsuarioEntity.TABLE, null,
                UsuarioEntity.COL_CORREO + "=?", new String[]{correo},
                null, null, null);
        UsuarioEntity entity = null;
        if (c.moveToFirst()) {
            entity = fromCursor(c);
        }
        c.close();
        return entity;
    }

    @Override
    public List<UsuarioEntity> findAll() {
        List<UsuarioEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(UsuarioEntity.TABLE, null,
                null, null, null, null, null);
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public int update(UsuarioEntity usuario) {
        ContentValues values = new ContentValues();
        values.put(UsuarioEntity.COL_CORREO, usuario.getCorreo());
        values.put(UsuarioEntity.COL_CONTRASENA_HASH, usuario.getContrasenaHash());
        values.put(UsuarioEntity.COL_NOMBRE_COMPLETO, usuario.getNombreCompleto());
        return dbManager.getWritableDb().update(UsuarioEntity.TABLE, values,
                UsuarioEntity.COL_ID + "=?", new String[]{String.valueOf(usuario.getId())});
    }

    @Override
    public int delete(int id) {
        return dbManager.getWritableDb().delete(UsuarioEntity.TABLE,
                UsuarioEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    private UsuarioEntity fromCursor(Cursor c) {
        UsuarioEntity e = new UsuarioEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(UsuarioEntity.COL_ID)));
        e.setCorreo(c.getString(c.getColumnIndexOrThrow(UsuarioEntity.COL_CORREO)));
        e.setContrasenaHash(c.getString(c.getColumnIndexOrThrow(UsuarioEntity.COL_CONTRASENA_HASH)));
        e.setNombreCompleto(c.getString(c.getColumnIndexOrThrow(UsuarioEntity.COL_NOMBRE_COMPLETO)));
        e.setFechaCreacion(c.getString(c.getColumnIndexOrThrow(UsuarioEntity.COL_FECHA_CREACION)));
        return e;
    }
}
