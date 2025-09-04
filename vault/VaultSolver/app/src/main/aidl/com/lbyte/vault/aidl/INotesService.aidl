package com.lbyte.vault.aidl;

interface INotesService {
    String readAllNotes();
    boolean addNote(String title, String body);
    boolean deleteNote(int id);
}
