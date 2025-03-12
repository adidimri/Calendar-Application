package com.stacktips.calendar.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.stacktips.calendar.data.model.Note;
import com.stacktips.calendar.data.repository.NoteRepository;

import java.util.List;

public class NoteViewModel extends ViewModel {
    private final NoteRepository noteRepository;
    private final MutableLiveData<List<Note>> notesLiveData;

    public NoteViewModel() {
        noteRepository = new NoteRepository();
        notesLiveData = noteRepository.getNotes();
    }

    public LiveData<List<Note>> getNotes() {
        return notesLiveData;
    }

    public void addNewNote() {
        noteRepository.addNewNote(new Note());
    }

    public void saveNotesList(List<Note> notesList) {
        noteRepository.saveNotesList(notesList);
    }
}
