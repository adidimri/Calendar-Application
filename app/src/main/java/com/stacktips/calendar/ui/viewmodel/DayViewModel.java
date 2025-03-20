package com.stacktips.calendar.ui.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.stacktips.calendar.data.model.Day;
import com.stacktips.calendar.data.model.Note;
import com.stacktips.calendar.data.repository.DayRepository;
import com.stacktips.calendar.utils.DateColorManager;
import com.stacktips.calendar.utils.DayManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DayViewModel extends AndroidViewModel {
    private final DayRepository dayRepository;
    private final MutableLiveData<List<Note>> notesLiveData;
    private final MutableLiveData<Day> dayLiveData;  // Use MutableLiveData to allow updates
//    private final MutableLiveData<List<Day>> allDaysLiveData = new MutableLiveData<>();
    private final MutableLiveData<Map<String, String>> dateColorsLiveData = new MutableLiveData<>();
    private final ExecutorService executorService;  // Executor service to manage background threads
    private String currentDate;
    private Day currentDay;


    public DayViewModel(Application application) {
        super(application);
        dayRepository = new DayRepository(application);
        notesLiveData = dayRepository.getNotes();
        dayLiveData = dayRepository.getDayLiveData();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Note>> getNotes() {
        return notesLiveData;
    }

    public void addEmptyNoteToCurrentDay() {
        currentDay.addEmptyNote();
        insertDay(currentDay);
    }

    public void updateDayNotes(List<Note> notesList) {
        HashMap<String, Integer> dayValues = convertNotesToDayValues(notesList);
        Day day = new Day(currentDate, dayValues);
        currentDay = day;
        insertDay(day);
    }

    private HashMap<String, Integer> convertNotesToDayValues(List<Note> notesList) {
        HashMap<String, Integer> dayValues = new HashMap<>();
        for (Note note : notesList) {
            dayValues.put(note.getName(), note.getScore());
        }
        return dayValues;
    }

    public void insertDay(Day day) {
        dayRepository.insert(day);
        notesLiveData.postValue(convertDayValuesToNotes(day));
    }

    public void getDay(String date) {
        executorService.submit(() -> {
            Day day = dayRepository.getDay(date);
            if (day == null) {
                day = new Day(currentDate, new HashMap<>());
            }
            currentDay = day;
            dayLiveData.postValue(day);
            notesLiveData.postValue(convertDayValuesToNotes(day));
        });
    }

    public void getAllDays() {
        executorService.submit(() -> {
            List<Day> allDays = dayRepository.getAllDays();
            if (allDays != null) {
                List<Day> missingDays = DayManager.fillMissingDays(allDays);
                if (!missingDays.isEmpty()) {
                    insertAllDay(missingDays);
                }
                allDays.addAll(missingDays);
                orderAllDays(allDays);
                postDateColors(allDays);
            }
        });
    }

    private void postDateColors(List<Day> allDays) {
        Map<String, String> dateColors = new HashMap<>();
        double currentScore = 0;
        for(Day today: allDays) {
            if (currentScore > 0) {
                currentScore -= 1;
            } else if (currentScore < 0) {
                currentScore += 1;
            }
            double todayScore = 0;
            List<Note> todayNotes = convertDayValuesToNotes(today);
            for(Note note: todayNotes) {
                todayScore += note.getScore();
            }
            currentScore += todayScore;
            if (currentScore > 10) {
                currentScore = 10;
            } else if(currentScore < -10) {
                currentScore = -10;
            }

            String todayColorInHex = DateColorManager.getHexColor((int) Math.round(currentScore));
            dateColors.put(today.getDate(), todayColorInHex);
        }
        dateColorsLiveData.postValue(dateColors);
    }

    private void insertAllDay(List<Day> missingDays) {
        dayRepository.insertAllDays(missingDays);
    }

    private void orderAllDays(List<Day> allDays) {
        Collections.sort(allDays, new Comparator<Day>() {
            @Override
            public int compare(Day day1, Day day2) {
                Date date1 = day1.parseDate(day1.getDate());
                Date date2 = day2.parseDate(day2.getDate());

                // Compare the two Date objects
                if (date1 != null && date2 != null) {
                    return date1.compareTo(date2);
                }
                return 0;
            }
        });
    }

    private List<Note> convertDayValuesToNotes(Day day) {
        List<Note> notesList = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : day.getNotes().entrySet()) {
            String key = entry.getKey();
            int value = entry.getValue();
            Note note = new Note(key, value);
            notesList.add(note);
        }
        // Sort the notes by name in alphabetical order
        Collections.sort(notesList, new Comparator<Note>() {
            @Override
            public int compare(Note note1, Note note2) {
                return note1.getName().compareTo(note2.getName());  // Compare by name (alphabetically)
            }
        });
        return notesList;
    }

    public LiveData<Day> getDayLiveData() {
        return dayLiveData;
    }

    public void updateCurrentDate(String selectedDate) {
        currentDate = selectedDate;
    }

    public void addNextTenDaysToDB(Date date) {
        SimpleDateFormat dateAsSimpleDateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String selectedDate = String.format(dateAsSimpleDateFormat.format(date));
        List<Day> nextTenDays = DayManager.addNextTenDays(selectedDate);
        executorService.execute(() -> dayRepository.insertAllDays(nextTenDays));
    }

    public LiveData<Map<String, String>> getDateColorsLiveData() {
        return dateColorsLiveData;
    }
}
