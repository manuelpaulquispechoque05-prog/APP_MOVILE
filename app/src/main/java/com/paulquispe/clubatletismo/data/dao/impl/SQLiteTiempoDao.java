package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.TiempoDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.TiempoEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLiteTiempoDao implements TiempoDao {

    private final DatabaseManager dbManager;

    public SQLiteTiempoDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(TiempoEntity entity) {
        ContentValues values = new ContentValues();
        values.put(TiempoEntity.COL_ATLETA_ID, entity.getAtletaId());
        values.put(TiempoEntity.COL_PRUEBA, entity.getPrueba());
        values.put(TiempoEntity.COL_TIEMPO_MILLIS, entity.getTiempoMillis());
        values.put(TiempoEntity.COL_CARRIL, entity.getCarril());
        values.put(TiempoEntity.COL_ES_TOP, entity.isEsTop() ? 1 : 0);
        return dbManager.getWritableDb().insert(TiempoEntity.TABLE, null, values);
    }

    @Override
    public int update(TiempoEntity entity) {
        ContentValues values = new ContentValues();
        values.put(TiempoEntity.COL_ATLETA_ID, entity.getAtletaId());
        values.put(TiempoEntity.COL_PRUEBA, entity.getPrueba());
        values.put(TiempoEntity.COL_TIEMPO_MILLIS, entity.getTiempoMillis());
        values.put(TiempoEntity.COL_CARRIL, entity.getCarril());
        values.put(TiempoEntity.COL_ES_TOP, entity.isEsTop() ? 1 : 0);
        return dbManager.getWritableDb().update(TiempoEntity.TABLE, values,
                TiempoEntity.COL_ID + "=?", new String[]{String.valueOf(entity.getId())});
    }

    @Override
    public TiempoEntity findById(int id) {
        Cursor c = dbManager.getReadableDb().query(TiempoEntity.TABLE, null,
                TiempoEntity.COL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        TiempoEntity e = null;
        if (c.moveToFirst()) {
            e = fromCursor(c);
        }
        c.close();
        return e;
    }

    @Override
    public int delete(int id) {
        return dbManager.getWritableDb().delete(TiempoEntity.TABLE,
                TiempoEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    @Override
    public List<TiempoEntity> findByAtletaId(int atletaId) {
        List<TiempoEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(TiempoEntity.TABLE, null,
                TiempoEntity.COL_ATLETA_ID + "=?", new String[]{String.valueOf(atletaId)},
                null, null, TiempoEntity.COL_TIEMPO_MILLIS + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<TiempoEntity> findTop2ByAtletaId(int atletaId) {
        List<TiempoEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(TiempoEntity.TABLE, null,
                TiempoEntity.COL_ATLETA_ID + "=?", new String[]{String.valueOf(atletaId)},
                null, null, TiempoEntity.COL_TIEMPO_MILLIS + " ASC", "2");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<TiempoEntity> findAll() {
        List<TiempoEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(TiempoEntity.TABLE, null,
                null, null, null, null, TiempoEntity.COL_FECHA_REGISTRO + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    private TiempoEntity fromCursor(Cursor c) {
        TiempoEntity e = new TiempoEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(TiempoEntity.COL_ID)));
        if (!c.isNull(c.getColumnIndexOrThrow(TiempoEntity.COL_ATLETA_ID))) {
            e.setAtletaId(c.getInt(c.getColumnIndexOrThrow(TiempoEntity.COL_ATLETA_ID)));
        }
        e.setPrueba(c.getString(c.getColumnIndexOrThrow(TiempoEntity.COL_PRUEBA)));
        e.setTiempoMillis(c.getLong(c.getColumnIndexOrThrow(TiempoEntity.COL_TIEMPO_MILLIS)));
        e.setCarril(c.getInt(c.getColumnIndexOrThrow(TiempoEntity.COL_CARRIL)));
        e.setEsTop(c.getInt(c.getColumnIndexOrThrow(TiempoEntity.COL_ES_TOP)) == 1);
        e.setFechaRegistro(c.getString(c.getColumnIndexOrThrow(TiempoEntity.COL_FECHA_REGISTRO)));
        return e;
    }
}
