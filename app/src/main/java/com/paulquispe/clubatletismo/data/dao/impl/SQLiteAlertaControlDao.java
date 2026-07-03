package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.AlertaControlDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.AlertaControlEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLiteAlertaControlDao implements AlertaControlDao {

    private final DatabaseManager dbManager;

    public SQLiteAlertaControlDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public long insert(AlertaControlEntity entity) {
        ContentValues values = new ContentValues();
        values.put(AlertaControlEntity.COL_ATLETA_ID, entity.getAtletaId());
        values.put(AlertaControlEntity.COL_ATENDIDA, entity.isAtendida() ? 1 : 0);
        return dbManager.getWritableDb().insert(AlertaControlEntity.TABLE, null, values);
    }

    @Override
    public List<AlertaControlEntity> findPendientesByAtletaId(int atletaId) {
        List<AlertaControlEntity> list = new ArrayList<>();
        Cursor c = dbManager.getReadableDb().query(AlertaControlEntity.TABLE, null,
                AlertaControlEntity.COL_ATLETA_ID + "=? AND " + AlertaControlEntity.COL_ATENDIDA + "=0",
                new String[]{String.valueOf(atletaId)},
                null, null, AlertaControlEntity.COL_FECHA_CREACION + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    @Override
    public int marcarAtendida(int id) {
        ContentValues values = new ContentValues();
        values.put(AlertaControlEntity.COL_ATENDIDA, 1);
        return dbManager.getWritableDb().update(AlertaControlEntity.TABLE, values,
                AlertaControlEntity.COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    private AlertaControlEntity fromCursor(Cursor c) {
        AlertaControlEntity e = new AlertaControlEntity();
        e.setId(c.getInt(c.getColumnIndexOrThrow(AlertaControlEntity.COL_ID)));
        e.setAtletaId(c.getInt(c.getColumnIndexOrThrow(AlertaControlEntity.COL_ATLETA_ID)));
        e.setAtendida(c.getInt(c.getColumnIndexOrThrow(AlertaControlEntity.COL_ATENDIDA)) == 1);
        e.setFechaCreacion(c.getString(c.getColumnIndexOrThrow(AlertaControlEntity.COL_FECHA_CREACION)));
        return e;
    }
}
