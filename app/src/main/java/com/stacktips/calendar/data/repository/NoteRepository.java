package com.stacktips.calendar.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.stacktips.calendar.data.model.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteRepository {
    private final MutableLiveData<List<Note>> notesLiveData = new MutableLiveData<>();
    private List<Note> notesList = new ArrayList<>();

    public NoteRepository() {
        // Initialize with some dummy data
        List<Note> notes = new ArrayList<>();
        notesList.add(new Note("בורגר", 95));
        notesList.add(new Note("כושר", 88));
        notesList.add(new Note("דיג", 92));
        notesList.add(new Note("עדן", 85));
        notesList.add(new Note("רופלקופטר", 100));
        notesLiveData.setValue(notesList);
    }

    public MutableLiveData<List<Note>> getNotes() {
        return notesLiveData;
    }

    public void addNewNote(Note note) {
        notesList.add(note);
        notesLiveData.setValue(new ArrayList<>(notesList)); // Update LiveData
    }

    public void saveNotesList(List<Note> notesList) {
        this.notesList = notesList;
    }
}
