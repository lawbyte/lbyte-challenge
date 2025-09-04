package com.lbyte.notes.provider;

import android.net.Uri;

public final class NotesContract {
    public static final String AUTHORITY = "com.lbyte.notes";
    public static final Uri BASE_URI = Uri.parse("content://" + AUTHORITY);
    public static final String PATH_ENTRIES = "entries";
    public static final Uri ENTRIES_URI = BASE_URI.buildUpon().appendPath(PATH_ENTRIES).build();

    public static final String TABLE = "notes";
    public static final String COL_ID = "_id";
    public static final String COL_TITLE = "title";
    public static final String COL_BODY = "body";

    private NotesContract() {}
}
