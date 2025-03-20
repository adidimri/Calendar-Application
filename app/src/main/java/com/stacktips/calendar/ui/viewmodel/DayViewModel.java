package com.stacktips.calendar.ui.viewmodel;

import android.app.Application;
import android.os.Handler;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.stacktips.calendar.data.model.Day;
import com.stacktips.calendar.data.model.Note;
import com.stacktips.calendar.data.repository.DayRepository;

import java.util.List;

public class DayViewModel extends AndroidViewModel {
    private final DayRepository dayRepository;
    private final MutableLiveData<List<Note>> notesLiveData;
    private final MutableLiveData<Day> dayLiveData;  // Use MutableLiveData to allow updates


    public DayViewModel(Application application) {
        super(application);
        dayRepository = new DayRepository(application);
        notesLiveData = dayRepository.getNotes();
        dayLiveData = dayRepository.getDayLiveData();
    }

    public LiveData<List<Note>> getNotes() {
        return notesLiveData;
    }

    public void addNewNote() {
        dayRepository.addNewNote(new Note());
    }

    public void saveNotesList(List<Note> notesList) {
        dayRepository.saveNotesList(notesList);
    }

    // Insert method (runs in background thread)
    public void insert(Day day) {
        new Handler().post(() -> {
            dayRepository.insert(day);  // Perform the insert on a background thread
        });
    }

    public void getDay(String date) {
        new Handler().post(() -> {
            dayRepository.getDay(date);
        });
    }

    // Return LiveData to be observed
    public LiveData<Day> getDayLiveData() {
        return dayLiveData;
    }
}
