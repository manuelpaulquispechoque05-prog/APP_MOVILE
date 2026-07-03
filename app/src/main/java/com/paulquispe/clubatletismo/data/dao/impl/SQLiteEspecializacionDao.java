package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.EspecializacionDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.EspecializacionEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLiteEspecializacionDao implements EspecializacionDao {

    private final DatabaseManager dbManager;

    public SQLiteEspecializacionDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(EspecializacionEntity entity) {
        ContentValues values = new ContentValues();
        values.put(EspecializacionEntity.COL_NOMBRE, entity.getNombre());
        values.put(EspecializacionEntity.COL_TIPO, entity.getTipo());
        return dbManager.getWritableDb().insert(EspecializacionEntity.TABLE, null, values);
    }

    @Override
    public List<EspecializacionEntity> findAll() {
        List<EspecializacionEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(EspecializacionEntity.TABLE, null,
                null, null, null, null, EspecializacionEntity.COL_TIPO + " ASC, " + EspecializacionEntity.COL_NOMBRE + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<EspecializacionEntity> findByTipo(String tipo) {
        List<EspecializacionEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(EspecializacionEntity.TABLE, null,
                EspecializacionEntity.COL_TIPO + "=?", new String[]{tipo},
                null, null, EspecializacionEntity.COL_NOMBRE + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public EspecializacionEntity findById(int id) {
        Cursor c = dbManager.getReadableDb().query(EspecializacionEntity.TABLE, null,
                EspecializacionEntity.COL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        EspecializacionEntity e = null;
        if (c.moveToFirst()) {
            e = fromCursor(c);
        }
        c.close();
        return e;
    }

    @Override
    public int update(EspecializacionEntity entity) {
        ContentValues values = new ContentValues();
        values.put(EspecializacionEntity.COL_NOMBRE, entity.getNombre());
        values.put(EspecializacionEntity.COL_TIPO, entity.getTipo());
        return dbManager.getWritableDb().update(EspecializacionEntity.TABLE, values,
                EspecializacionEntity.COL_ID + "=?", new String[]{String.valueOf(entity.getId())});
    }

    @Override
    public int delete(int id) {
        return dbManager.getWritableDb().delete(EspecializacionEntity.TABLE,
                EspecializacionEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    private EspecializacionEntity fromCursor(Cursor c) {
        EspecializacionEntity e = new EspecializacionEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(EspecializacionEntity.COL_ID)));
        e.setNombre(c.getString(c.getColumnIndexOrThrow(EspecializacionEntity.COL_NOMBRE)));
        e.setTipo(c.getString(c.getColumnIndexOrThrow(EspecializacionEntity.COL_TIPO)));
        return e;
    }
}
