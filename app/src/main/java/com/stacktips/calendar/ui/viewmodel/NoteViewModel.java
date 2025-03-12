package com.stacktips.calendar.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import android.os.Handler;

import com.stacktips.calendar.data.model.Note;
import com.stacktips.calendar.data.repository.NoteRepository;

import java.util.ArrayList;
import java.util.List;

public class NoteViewModel extends ViewModel {
    private final NoteRepository noteRepository;
    private final MutableLiveData<List<Note>> notesLiveData;

    public NoteViewModel() {
        noteRepository = new NoteRepository();
        notesLiveData = noteRepository.getNotes();
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                // Create a new list of notes after 10 seconds
//                List<Note> updatedNotes = new ArrayList<>();
//                updatedNotes.add(new Note("עדי", "10"));
//                updatedNotes.add(new Note("המלך", "20"));
//
//                // Update LiveData with the new notes
//                notesLiveData.setValue(updatedNotes);
//            }
//        }, 10000); // 10 seconds (10,000 milliseconds)
    }

    public LiveData<List<Note>> getNotes() {
        return notesLiveData;
    }

    public void addNote(Note note) {
        noteRepository.addNote(note);
    }

}
