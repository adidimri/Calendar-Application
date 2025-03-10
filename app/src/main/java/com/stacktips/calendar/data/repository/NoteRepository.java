package com.stacktips.calendar.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.stacktips.calendar.data.model.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteRepository {
    private final MutableLiveData<List<Note>> notesLiveData = new MutableLiveData<>();
    private final List<Note> notesList = new ArrayList<>();

    public NoteRepository() {
        // Initialize with some dummy data
        notesList.add(new Note("First Note", "This is a sample note."));
        notesLiveData.setValue(notesList);
    }

    public LiveData<List<Note>> getNotes() {
        return notesLiveData;
    }

    public void addNote(Note note) {
        notesList.add(note);
        notesLiveData.setValue(new ArrayList<>(notesList)); // Update LiveData
    }
}
