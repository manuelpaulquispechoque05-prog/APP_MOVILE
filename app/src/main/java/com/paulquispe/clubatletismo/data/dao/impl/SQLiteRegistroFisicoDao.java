package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.RegistroFisicoDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.RegistroFisicoEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLiteRegistroFisicoDao implements RegistroFisicoDao {

    private final DatabaseManager dbManager;

    public SQLiteRegistroFisicoDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(RegistroFisicoEntity entity) {
        ContentValues values = new ContentValues();
        values.put(RegistroFisicoEntity.COL_ATLETA_ID, entity.getAtletaId());
        values.put(RegistroFisicoEntity.COL_PESO_KG, entity.getPesoKg());
        values.put(RegistroFisicoEntity.COL_ESTATURA_M, entity.getEstaturaM());
        return dbManager.getWritableDb().insert(RegistroFisicoEntity.TABLE, null, values);
    }

    @Override
    public int update(RegistroFisicoEntity entity) {
        ContentValues values = new ContentValues();
        values.put(RegistroFisicoEntity.COL_PESO_KG, entity.getPesoKg());
        values.put(RegistroFisicoEntity.COL_ESTATURA_M, entity.getEstaturaM());
        return dbManager.getWritableDb().update(RegistroFisicoEntity.TABLE, values,
                RegistroFisicoEntity.COL_ID + "=?", new String[]{String.valueOf(entity.getId())});
    }

    @Override
    public int delete(int id) {
        return dbManager.getWritableDb().delete(RegistroFisicoEntity.TABLE,
                RegistroFisicoEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    @Override
    public List<RegistroFisicoEntity> findByAtletaId(int atletaId) {
        List<RegistroFisicoEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(RegistroFisicoEntity.TABLE, null,
                RegistroFisicoEntity.COL_ATLETA_ID + "=?", new String[]{String.valueOf(atletaId)},
                null, null, RegistroFisicoEntity.COL_FECHA_REGISTRO + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public RegistroFisicoEntity findUltimoByAtletaId(int atletaId) {
        Cursor c = dbManager.getReadableDb().query(RegistroFisicoEntity.TABLE, null,
                RegistroFisicoEntity.COL_ATLETA_ID + "=?", new String[]{String.valueOf(atletaId)},
                null, null, RegistroFisicoEntity.COL_FECHA_REGISTRO + " DESC", "1");
        RegistroFisicoEntity e = null;
        if (c.moveToFirst()) {
            e = fromCursor(c);
        }
        c.close();
        return e;
    }

    private RegistroFisicoEntity fromCursor(Cursor c) {
        RegistroFisicoEntity e = new RegistroFisicoEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(RegistroFisicoEntity.COL_ID)));
        e.setAtletaId(c.getInt(c.getColumnIndexOrThrow(RegistroFisicoEntity.COL_ATLETA_ID)));
        e.setPesoKg(c.getDouble(c.getColumnIndexOrThrow(RegistroFisicoEntity.COL_PESO_KG)));
        if (!c.isNull(c.getColumnIndexOrThrow(RegistroFisicoEntity.COL_ESTATURA_M))) {
            e.setEstaturaM(c.getDouble(c.getColumnIndexOrThrow(RegistroFisicoEntity.COL_ESTATURA_M)));
        }
        e.setFechaRegistro(c.getString(c.getColumnIndexOrThrow(RegistroFisicoEntity.COL_FECHA_REGISTRO)));
        return e;
    }
}
