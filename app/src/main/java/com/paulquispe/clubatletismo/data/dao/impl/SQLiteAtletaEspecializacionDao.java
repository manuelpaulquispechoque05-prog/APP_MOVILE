package com.paulquispe.clubatletismo.data.dao.impl;

import android.content.ContentValues;
import android.database.Cursor;

import com.paulquispe.clubatletismo.data.dao.AtletaEspecializacionDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.AtletaEspecializacionEntity;
import com.paulquispe.clubatletismo.data.model.EspecializacionEntity;

import java.util.ArrayList;
import java.util.List;

public class SQLiteAtletaEspecializacionDao implements AtletaEspecializacionDao {

    private final DatabaseManager dbManager;

    public SQLiteAtletaEspecializacionDao(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public void insert(int atletaId, int especializacionId) {
        ContentValues values = new ContentValues();
        values.put(AtletaEspecializacionEntity.COL_ATLETA_ID, atletaId);
        values.put(AtletaEspecializacionEntity.COL_ESPECIALIZACION_ID, especializacionId);
        dbManager.getWritableDb().insertWithOnConflict(AtletaEspecializacionEntity.TABLE, null,
                values, android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE);
    }

    @Override
    public List<EspecializacionEntity> findEspecializacionesByAtletaId(int atletaId) {
        List<EspecializacionEntity> list = new ArrayList<>();
        String query = "SELECT e.* FROM " + EspecializacionEntity.TABLE + " e " +
                "INNER JOIN " + AtletaEspecializacionEntity.TABLE + " ae " +
                "ON e." + EspecializacionEntity.COL_ID + " = ae." + AtletaEspecializacionEntity.COL_ESPECIALIZACION_ID +
                " WHERE ae." + AtletaEspecializacionEntity.COL_ATLETA_ID + " = ?";
        Cursor c = dbManager.getReadableDb().rawQuery(query, new String[]{String.valueOf(atletaId)});
        while (c.moveToNext()) {
            EspecializacionEntity e = new EspecializacionEntity();
            e.setId(c.getInt(c.getColumnIndexOrThrow(EspecializacionEntity.COL_ID)));
            e.setNombre(c.getString(c.getColumnIndexOrThrow(EspecializacionEntity.COL_NOMBRE)));
            e.setTipo(c.getString(c.getColumnIndexOrThrow(EspecializacionEntity.COL_TIPO)));
            list.add(e);
        }
        c.close();
        return list;
    }

    @Override
    public void deleteByAtletaId(int atletaId) {
        dbManager.getWritableDb().delete(AtletaEspecializacionEntity.TABLE,
                AtletaEspecializacionEntity.COL_ATLETA_ID + "=?",
                new String[]{String.valueOf(atletaId)});
    }
}
