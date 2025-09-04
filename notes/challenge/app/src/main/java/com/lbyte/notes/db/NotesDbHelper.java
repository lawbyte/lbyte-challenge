package com.lbyte.notes.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import static com.lbyte.notes.provider.NotesContract.*;

public class NotesDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "vault.db";
    private static final int DB_VERSION = 1;

    public NotesDbHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY," +
                COL_TITLE + " TEXT NOT NULL," +
                COL_BODY + " TEXT NOT NULL" +
                ")");
        // Seed data (including the flag)
        db.execSQL("INSERT INTO " + TABLE + " VALUES (1,'Welcome','Your private notes vault')");
        db.execSQL("INSERT INTO " + TABLE + " VALUES (2,'Hint','Official UI only... right?')");
        db.execSQL("INSERT INTO " + TABLE + " VALUES (31337,'FLAG','lbyte{flag_test_123}')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }
}
