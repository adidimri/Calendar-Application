package com.stacktips.calendar.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.stacktips.calendar.data.converter.HashMapConverter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

@Entity(tableName = "day_table")
public class Day {
    @PrimaryKey
    @androidx.annotation.NonNull
    private String date; // Format: dd.mm.yy

    @TypeConverters(HashMapConverter.class)
    private HashMap<String, Integer> notes;

    public Day(String date, HashMap<String, Integer> notes) {
        this.date = date;
        this.notes = notes;
    }

    public String getDate() {
        return date;
    }

    public HashMap<String, Integer> getNotes() {
        return notes;
    }

    public void addEmptyNote() {
        String name = "מטלה";
        Integer score = 0;
        addNote(name, score);
    }

    public void addNote(String name, Integer score) {
        if (!notes.containsKey(name)) {
            notes.put(name, score);
        } else {
            addEmptyNote(name, score, 1);
        }
    }

    private void addEmptyNote(String name, Integer score, int counter) {
        String newName = name + " " + counter;
        if (notes.containsKey(newName)) {
            System.out.println("Key exists already in day's values!");
            addEmptyNote(name,score, counter + 1);
        } else {
            notes.put(newName, score);
        }
    }

    // Method to parse the string date to Date object
    public Date parseDate(String dateString) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
        try {
            return sdf.parse(dateString);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
