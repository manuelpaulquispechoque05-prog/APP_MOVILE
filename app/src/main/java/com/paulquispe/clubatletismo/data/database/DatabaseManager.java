package com.paulquispe.clubatletismo.data.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

public class DatabaseManager {

    private static DatabaseManager instance;
    private final DatabaseHelper helper;

    private DatabaseManager(Context context) {
        helper = new DatabaseHelper(context.getApplicationContext());
    }

    public static synchronized DatabaseManager getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseManager(context);
        }
        return instance;
    }

    public SQLiteDatabase getWritableDb() {
        return helper.getWritableDatabase();
    }

    public SQLiteDatabase getReadableDb() {
        return helper.getReadableDatabase();
    }
}
