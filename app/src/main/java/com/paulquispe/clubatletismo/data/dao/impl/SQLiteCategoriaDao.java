package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.CategoriaDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.CategoriaEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLiteCategoriaDao implements CategoriaDao {

    private final DatabaseManager dbManager;

    public SQLiteCategoriaDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(CategoriaEntity entity) {
        ContentValues values = new ContentValues();
        values.put(CategoriaEntity.COL_NOMBRE, entity.getNombre());
        values.put(CategoriaEntity.COL_EDAD_MIN, entity.getEdadMin());
        values.put(CategoriaEntity.COL_EDAD_MAX, entity.getEdadMax());
        return dbManager.getWritableDb().insert(CategoriaEntity.TABLE, null, values);
    }

    @Override
    public List<CategoriaEntity> findAll() {
        List<CategoriaEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(CategoriaEntity.TABLE, null,
                null, null, null, null, CategoriaEntity.COL_EDAD_MIN + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public CategoriaEntity findById(int id) {
        Cursor c = dbManager.getReadableDb().query(CategoriaEntity.TABLE, null,
                CategoriaEntity.COL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        CategoriaEntity e = null;
        if (c.moveToFirst()) {
            e = fromCursor(c);
        }
        c.close();
        return e;
    }

    @Override
    public CategoriaEntity findByEdad(int edad) {
        Cursor c = dbManager.getReadableDb().query(CategoriaEntity.TABLE, null,
                CategoriaEntity.COL_EDAD_MIN + "<=? AND " + CategoriaEntity.COL_EDAD_MAX + ">=?",
                new String[]{String.valueOf(edad), String.valueOf(edad)},
                null, null, null);
        CategoriaEntity e = null;
        if (c.moveToFirst()) {
            e = fromCursor(c);
        }
        c.close();
        return e;
    }

    @Override
    public int update(CategoriaEntity entity) {
        ContentValues values = new ContentValues();
        values.put(CategoriaEntity.COL_NOMBRE, entity.getNombre());
        values.put(CategoriaEntity.COL_EDAD_MIN, entity.getEdadMin());
        values.put(CategoriaEntity.COL_EDAD_MAX, entity.getEdadMax());
        return dbManager.getWritableDb().update(CategoriaEntity.TABLE, values,
                CategoriaEntity.COL_ID + "=?", new String[]{String.valueOf(entity.getId())});
    }

    @Override
    public int delete(int id) {
        return dbManager.getWritableDb().delete(CategoriaEntity.TABLE,
                CategoriaEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    private CategoriaEntity fromCursor(Cursor c) {
        CategoriaEntity e = new CategoriaEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(CategoriaEntity.COL_ID)));
        e.setNombre(c.getString(c.getColumnIndexOrThrow(CategoriaEntity.COL_NOMBRE)));
        e.setEdadMin(c.getInt(c.getColumnIndexOrThrow(CategoriaEntity.COL_EDAD_MIN)));
        e.setEdadMax(c.getInt(c.getColumnIndexOrThrow(CategoriaEntity.COL_EDAD_MAX)));
        return e;
    }
}
