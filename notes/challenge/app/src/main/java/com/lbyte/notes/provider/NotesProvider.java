package com.lbyte.notes.provider;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.net.Uri;
import android.util.Log;

import com.lbyte.notes.db.NotesDbHelper;

import static com.lbyte.notes.provider.NotesContract.*;

public class NotesProvider extends ContentProvider {
    private static final String TAG = "NotesProvider";
    private static final int MATCH_ENTRIES = 1;

    private static final UriMatcher MATCHER = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        MATCHER.addURI(AUTHORITY, PATH_ENTRIES, MATCH_ENTRIES);
    }

    private NotesDbHelper helper;

    @Override
    public boolean onCreate() {
        helper = new NotesDbHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        final int match = MATCHER.match(uri);
        SQLiteDatabase db = helper.getReadableDatabase();

        if (match != MATCH_ENTRIES) return null;

        // -------------------------------
        // VULNERABILITY (on purpose):
        // We directly concatenate 'selection' into raw SQL WHERE clause.
        // A benign client should pass "42" to get a single row, but an attacker can pass "1 OR 1=1".
        // -------------------------------
        String where = (selection == null || selection.trim().isEmpty()) ? "1" : selection;
        String sql = "SELECT " + COL_ID + "," + COL_TITLE + "," + COL_BODY +
                     " FROM " + TABLE + " WHERE " + where;

        try {
            Cursor c = db.rawQuery(sql, null);
            if (getContext() != null) c.setNotificationUri(getContext().getContentResolver(), uri);
            Log.i(TAG, "query: " + sql);
            return c;
        } catch (SQLiteException e) {
            Log.e(TAG, "Bad query: " + sql, e);
            return null;
        }
    }

    @Override
    public String getType(Uri uri) {
        return "vnd.android.cursor.dir/vnd.com.lbyte.notes.entry";
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        if (MATCHER.match(uri) != MATCH_ENTRIES) return null;
        SQLiteDatabase db = helper.getWritableDatabase();
        long id = db.insert(TABLE, null, values);
        if (id == -1) return null;
        Uri out = ENTRIES_URI.buildUpon().appendPath(Long.toString(id)).build();
        if (getContext() != null) getContext().getContentResolver().notifyChange(ENTRIES_URI, null);
        return out;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        if (MATCHER.match(uri) != MATCH_ENTRIES) return 0;
        return helper.getWritableDatabase().delete(TABLE, selection, selectionArgs);
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        if (MATCHER.match(uri) != MATCH_ENTRIES) return 0;
        return helper.getWritableDatabase().update(TABLE, values, selection, selectionArgs);
    }
}
