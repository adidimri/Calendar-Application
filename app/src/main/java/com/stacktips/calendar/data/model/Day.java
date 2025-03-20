package com.stacktips.calendar.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.stacktips.calendar.data.converter.HashMapConverter;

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
}
