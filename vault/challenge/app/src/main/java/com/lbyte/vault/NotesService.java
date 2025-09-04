package com.lbyte.vault;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import com.lbyte.vault.aidl.INotesService;

public class NotesService extends Service {
    private static final String TAG = "Vault/NotesService";
    private NotesStore store;

    @Override
    public void onCreate() {
        super.onCreate();
        store = new NotesStore(getApplicationContext());
        Log.i(TAG, "Service created (exported, no permission checks!)");
    }

    private final INotesService.Stub binder = new INotesService.Stub() {
        @Override
        public String readAllNotes() {
            // VULN: No caller validation (getCallingUid / signature check)
            Log.i(TAG, "readAllNotes() called by uid=" + getCallingUid());
            return store.readAllNotesJson();
        }

        @Override
        public boolean addNote(String title, String body) {
            Log.i(TAG, "addNote() by uid=" + getCallingUid());
            return store.addNote(title, body);
        }

        @Override
        public boolean deleteNote(int id) {
            Log.i(TAG, "deleteNote(" + id + ") by uid=" + getCallingUid());
            return store.deleteNote(id);
        }
    };

    @Override
    public IBinder onBind(Intent intent) {
        Log.i(TAG, "onBind: " + intent);
        return binder;
    }
}

/*
FIX (for reference, not used in challenge):
- Require a signature-level permission in manifest and onBind reject others.
- In every AIDL call, verify getCallingUid() belongs to com.lbyte.vault (PackageManager).
- Or set android:exported="false" and use explicit binding within same app / signature.
*/
