package com.lbyte.vault.aidl;

interface INotesService {
    /** Returns a JSON string: [{"id":1,"title":"...","body":"..."}, ...] */
    String readAllNotes();

    /** Adds a note; returns true if stored */
    boolean addNote(String title, String body);

    /** Deletes by id; returns true on success */
    boolean deleteNote(int id);
}
