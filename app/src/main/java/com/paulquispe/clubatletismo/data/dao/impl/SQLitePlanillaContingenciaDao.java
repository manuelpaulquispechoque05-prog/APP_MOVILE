package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.PlanillaContingenciaDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.PlanillaContingenciaEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLitePlanillaContingenciaDao implements PlanillaContingenciaDao {

    private final DatabaseManager dbManager;

    public SQLitePlanillaContingenciaDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(PlanillaContingenciaEntity entity) {
        ContentValues values = new ContentValues();
        values.put(PlanillaContingenciaEntity.COL_ATLETA_ID, entity.getAtletaId());
        values.put(PlanillaContingenciaEntity.COL_ATLETA_NOMBRE, entity.getAtletaNombre());
        values.put(PlanillaContingenciaEntity.COL_PRUEBA, entity.getPrueba());
        values.put(PlanillaContingenciaEntity.COL_TIEMPO_MANUAL, entity.getTiempoManual());
        values.put(PlanillaContingenciaEntity.COL_SINCRONIZADO, entity.isSincronizado() ? 1 : 0);
        return dbManager.getWritableDb().insert(PlanillaContingenciaEntity.TABLE, null, values);
    }

    @Override
    public List<PlanillaContingenciaEntity> findAll() {
        List<PlanillaContingenciaEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(PlanillaContingenciaEntity.TABLE, null,
                null, null, null, null, PlanillaContingenciaEntity.COL_FECHA_REGISTRO + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<PlanillaContingenciaEntity> findByAtletaId(int atletaId) {
        List<PlanillaContingenciaEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(PlanillaContingenciaEntity.TABLE, null,
                PlanillaContingenciaEntity.COL_ATLETA_ID + "=?",
                new String[]{String.valueOf(atletaId)},
                null, null, PlanillaContingenciaEntity.COL_FECHA_REGISTRO + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public List<PlanillaContingenciaEntity> findBySincronizado(boolean sincronizado) {
        List<PlanillaContingenciaEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(PlanillaContingenciaEntity.TABLE, null,
                PlanillaContingenciaEntity.COL_SINCRONIZADO + "=?",
                new String[]{sincronizado ? "1" : "0"},
                null, null, PlanillaContingenciaEntity.COL_FECHA_REGISTRO + " ASC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public int marcarSincronizado(int id) {
        ContentValues values = new ContentValues();
        values.put(PlanillaContingenciaEntity.COL_SINCRONIZADO, 1);
        return dbManager.getWritableDb().update(PlanillaContingenciaEntity.TABLE, values,
                PlanillaContingenciaEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    @Override
    public void delete(int id) {
        dbManager.getWritableDb().delete(PlanillaContingenciaEntity.TABLE,
                PlanillaContingenciaEntity.COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    private PlanillaContingenciaEntity fromCursor(Cursor c) {
        PlanillaContingenciaEntity e = new PlanillaContingenciaEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(PlanillaContingenciaEntity.COL_ID)));
        if (!c.isNull(c.getColumnIndexOrThrow(PlanillaContingenciaEntity.COL_ATLETA_ID))) {
            e.setAtletaId(c.getInt(c.getColumnIndexOrThrow(PlanillaContingenciaEntity.COL_ATLETA_ID)));
        }
        e.setAtletaNombre(c.getString(c.getColumnIndexOrThrow(PlanillaContingenciaEntity.COL_ATLETA_NOMBRE)));
        e.setPrueba(c.getString(c.getColumnIndexOrThrow(PlanillaContingenciaEntity.COL_PRUEBA)));
        e.setTiempoManual(c.getString(c.getColumnIndexOrThrow(PlanillaContingenciaEntity.COL_TIEMPO_MANUAL)));
        e.setFechaRegistro(c.getString(c.getColumnIndexOrThrow(PlanillaContingenciaEntity.COL_FECHA_REGISTRO)));
        e.setSincronizado(c.getInt(c.getColumnIndexOrThrow(PlanillaContingenciaEntity.COL_SINCRONIZADO)) == 1);
        return e;
    }
}
