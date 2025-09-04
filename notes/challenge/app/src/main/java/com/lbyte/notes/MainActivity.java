package com.lbyte.notes;

import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.ComponentActivity;

import static com.lbyte.notes.provider.NotesContract.*;

public class MainActivity extends ComponentActivity {
    private TextView out;
    private EditText titleEt, bodyEt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        out = findViewById(R.id.output);
        titleEt = findViewById(R.id.titleEt);
        bodyEt  = findViewById(R.id.bodyEt);
        Button addBtn = findViewById(R.id.addBtn);
        Button listBtn = findViewById(R.id.listBtn);

        addBtn.setOnClickListener(v -> {
            ContentValues cv = new ContentValues();
            cv.put(COL_TITLE, titleEt.getText().toString());
            cv.put(COL_BODY, bodyEt.getText().toString());
            getContentResolver().insert(ENTRIES_URI, cv);
            titleEt.setText(""); bodyEt.setText("");
            listAll();
        });

        listBtn.setOnClickListener(v -> listAll());

        // Show initial data
        listAll();
    }

    private void listAll() {
        out.setText("");
        Cursor c = getContentResolver().query(ENTRIES_URI, null, "1=1", null, COL_ID + " ASC");
        if (c != null) {
            while (c.moveToNext()) {
                long id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
                String title = c.getString(c.getColumnIndexOrThrow(COL_TITLE));
                String body  = c.getString(c.getColumnIndexOrThrow(COL_BODY));
                out.append(id + " | " + title + " | " + body + "\n");
            }
            c.close();
        }
    }
}
