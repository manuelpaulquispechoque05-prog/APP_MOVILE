package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.PlanEntrenamientoDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.PlanEntrenamientoEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLitePlanEntrenamientoDao implements PlanEntrenamientoDao {

    private final DatabaseManager dbManager;

    public SQLitePlanEntrenamientoDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(PlanEntrenamientoEntity entity) {
        ContentValues values = new ContentValues();
        values.put(PlanEntrenamientoEntity.COL_ATLETA_ID, entity.getAtletaId());
        values.put(PlanEntrenamientoEntity.COL_FECHA, entity.getFecha());
        values.put(PlanEntrenamientoEntity.COL_HORA, entity.getHora());
        values.put(PlanEntrenamientoEntity.COL_TIPO, entity.getTipo());
        values.put(PlanEntrenamientoEntity.COL_OBSERVACIONES, entity.getObservaciones());
        values.put(PlanEntrenamientoEntity.COL_CREADO_POR, entity.getCreadoPor());
        return dbManager.getWritableDb().insert(PlanEntrenamientoEntity.TABLE, null, values);
    }

    @Override
    public int update(PlanEntrenamientoEntity entity) {
        ContentValues values = new ContentValues();
        values.put(PlanEntrenamientoEntity.COL_ATLETA_ID, entity.getAtletaId());
        values.put(PlanEntrenamientoEntity.COL_FECHA, entity.getFecha());
        values.put(PlanEntrenamientoEntity.COL_HORA, entity.getHora());
        values.put(PlanEntrenamientoEntity.COL_TIPO, entity.getTipo());
        values.put(PlanEntrenamientoEntity.COL_OBSERVACIONES, entity.getObservaciones());
        values.put(PlanEntrenamientoEntity.COL_CREADO_POR, entity.getCreadoPor());
        return dbManager.getWritableDb().update(PlanEntrenamientoEntity.TABLE, values,
                PlanEntrenamientoEntity.COL_ID + "=?", new String[]{String.valueOf(entity.getId())});
    }

    @Override
    public int delete(int id) {
        return dbManager.getWritableDb().delete(PlanEntrenamientoEntity.TABLE,
                PlanEntrenamientoEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    @Override
    public PlanEntrenamientoEntity findById(int id) {
        Cursor c = dbManager.getReadableDb().query(PlanEntrenamientoEntity.TABLE, null,
                PlanEntrenamientoEntity.COL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        PlanEntrenamientoEntity entity = null;
        if (c.moveToFirst()) {
            entity = fromCursor(c);
        }
        c.close();
        return entity;
    }

    @Override
    public List<PlanEntrenamientoEntity> findByFecha(String fecha) {
        List<PlanEntrenamientoEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(PlanEntrenamientoEntity.TABLE, null,
                PlanEntrenamientoEntity.COL_FECHA + "=?", new String[]{fecha},
                null, null, PlanEntrenamientoEntity.COL_HORA + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<PlanEntrenamientoEntity> findByAtletaId(int atletaId) {
        List<PlanEntrenamientoEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(PlanEntrenamientoEntity.TABLE, null,
                PlanEntrenamientoEntity.COL_ATLETA_ID + "=?", new String[]{String.valueOf(atletaId)},
                null, null, PlanEntrenamientoEntity.COL_FECHA + " DESC, " + PlanEntrenamientoEntity.COL_HORA + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<PlanEntrenamientoEntity> findAll() {
        List<PlanEntrenamientoEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(PlanEntrenamientoEntity.TABLE, null,
                null, null, null, null,
                PlanEntrenamientoEntity.COL_FECHA + " DESC, " + PlanEntrenamientoEntity.COL_HORA + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    private PlanEntrenamientoEntity fromCursor(Cursor c) {
        PlanEntrenamientoEntity e = new PlanEntrenamientoEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_ID)));
        if (!c.isNull(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_ATLETA_ID))) {
            e.setAtletaId(c.getInt(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_ATLETA_ID)));
        }
        e.setFecha(c.getString(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_FECHA)));
        e.setHora(c.getString(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_HORA)));
        e.setTipo(c.getString(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_TIPO)));
        e.setObservaciones(c.getString(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_OBSERVACIONES)));
        if (!c.isNull(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_CREADO_POR))) {
            e.setCreadoPor(c.getInt(c.getColumnIndexOrThrow(PlanEntrenamientoEntity.COL_CREADO_POR)));
        }
        return e;
    }
}
