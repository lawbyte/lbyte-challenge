package com.lbyte.vault;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.ComponentActivity;

public class MainActivity extends ComponentActivity {
    private NotesStore store;
    private TextView notesView;
    private EditText titleEt, bodyEt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        store = new NotesStore(getApplicationContext());

        notesView = findViewById(R.id.notesText);
        titleEt   = findViewById(R.id.titleEt);
        bodyEt    = findViewById(R.id.bodyEt);
        Button addBtn = findViewById(R.id.addBtn);
        Button refreshBtn = findViewById(R.id.refreshBtn);

        addBtn.setOnClickListener(v -> {
            store.addNote(titleEt.getText().toString(), bodyEt.getText().toString());
            titleEt.setText(""); bodyEt.setText("");
            refresh();
        });
        refreshBtn.setOnClickListener(v -> refresh());

        refresh();
    }

    private void refresh() {
        notesView.setText(store.readAllNotesJson());
    }
}
