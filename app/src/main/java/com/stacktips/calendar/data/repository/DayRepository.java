package com.stacktips.calendar.data.repository;

import android.app.Application;

import androidx.lifecycle.MutableLiveData;

import com.stacktips.calendar.data.dao.DayDao;
import com.stacktips.calendar.data.db.DayDatabase;
import com.stacktips.calendar.data.model.Day;
import com.stacktips.calendar.data.model.Note;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DayRepository {
    private final MutableLiveData<List<Note>> notesLiveData = new MutableLiveData<>();
    private List<Note> notesList = new ArrayList<>();
    private final MutableLiveData<Day> dayLiveData = new MutableLiveData<>();


    private final DayDao dayDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();


    public DayRepository(Application application) {
        DayDatabase db = DayDatabase.getInstance(application);
        dayDao = db.dayDao();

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

    public void insert(Day day) {
        executorService.execute(() -> dayDao.insert(day));
    }

    public void update(Day day) {
        executorService.execute(() -> dayDao.update(day));
    }

    public void getDay(String date) {
        executorService.execute(() -> {
            Day day = dayDao.getDay(date);
            dayLiveData.postValue(day);
        });
    }

    public void deleteDay(String date) {
        executorService.execute(() -> dayDao.deleteDay(date));
    }

    public MutableLiveData<Day> getDayLiveData() {
        return dayLiveData;
    }
}
