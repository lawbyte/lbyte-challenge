package com.lbyte.vault;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class NotesStore {
    private static final String PREF = "vault_prefs";
    private static final String KEY_NOTES = "notes_json";
    private static final String KEY_NEXT_ID = "next_id";
    private final SharedPreferences sp;

    public NotesStore(Context ctx) {
        sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        ensureSeeded();
    }

    private void ensureSeeded() {
        if (!sp.contains(KEY_NOTES)) {
            JSONArray arr = new JSONArray();
            try {
                arr.put(new JSONObject()
                        .put("id", 1)
                        .put("title", "Welcome")
                        .put("body", "This is a private notes vault."));
                arr.put(new JSONObject()
                        .put("id", 2)
                        .put("title", "How to use")
                        .put("body", "Only the official UI should reach the service."));
                // The "secret"
                arr.put(new JSONObject()
                        .put("id", 31337)
                        .put("title", "FLAG")
                        .put("body", "lbyte{flag_test_123}"));
            } catch (JSONException ignored) {}

            sp.edit()
              .putString(KEY_NOTES, arr.toString())
              .putInt(KEY_NEXT_ID, 31338)
              .apply();
        }
    }

    public synchronized String readAllNotesJson() {
        return sp.getString(KEY_NOTES, "[]");
    }

    public synchronized boolean addNote(String title, String body) {
        try {
            JSONArray arr = new JSONArray(readAllNotesJson());
            int nextId = sp.getInt(KEY_NEXT_ID, 100);
            JSONObject note = new JSONObject()
                    .put("id", nextId)
                    .put("title", title)
                    .put("body", body);
            arr.put(note);
            sp.edit()
              .putString(KEY_NOTES, arr.toString())
              .putInt(KEY_NEXT_ID, nextId + 1)
              .apply();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    public synchronized boolean deleteNote(int id) {
        try {
            JSONArray arr = new JSONArray(readAllNotesJson());
            JSONArray out = new JSONArray();
            boolean removed = false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject n = arr.getJSONObject(i);
                if (n.optInt("id") == id) {
                    removed = true;
                } else {
                    out.put(n);
                }
            }
            if (removed) {
                sp.edit().putString(KEY_NOTES, out.toString()).apply();
            }
            return removed;
        } catch (JSONException e) {
            return false;
        }
    }
}
