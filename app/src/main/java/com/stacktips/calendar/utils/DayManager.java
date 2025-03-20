package com.stacktips.calendar.utils;

import android.os.Build;

import com.stacktips.calendar.data.model.Day;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class DayManager {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static List<Day> fillMissingDays(List<Day> existingDays) {
        // Sort the existing days
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                existingDays.sort((d1, d2) -> LocalDate.parse(d1.getDate(), DATE_FORMATTER)
                        .compareTo(LocalDate.parse(d2.getDate(), DATE_FORMATTER)));
            }
        }

        if (existingDays.isEmpty()) return new ArrayList<>(); // No data, nothing to process

        // Get the range: first (earliest) and last (latest) date
        LocalDate startDate = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startDate = LocalDate.parse(existingDays.get(0).getDate(), DATE_FORMATTER);
        }
        LocalDate endDate = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            endDate = LocalDate.parse(existingDays.get(existingDays.size() - 1).getDate(), DATE_FORMATTER);
        }

        // Convert existing dates to a Set for fast lookup
        HashSet<String> existingDates = new HashSet<>();
        for (Day day : existingDays) {
            existingDates.add(day.getDate());
        }

        // List to store missing days
        List<Day> missingDays = new ArrayList<>();

        // Loop through the date range and add missing dates
        LocalDate currentDate = startDate;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            while (!currentDate.isAfter(endDate)) {
                String formattedDate = currentDate.format(DATE_FORMATTER);
                if (!existingDates.contains(formattedDate)) {
                    missingDays.add(new Day(formattedDate, new HashMap<>())); // Create new missing Day
                }
                currentDate = currentDate.plusDays(1); // Move to the next day
            }
        }

        return missingDays;
    }

    public static List<Day> addNextTenDays(String startDate) {
        List<Day> daysList = new ArrayList<>();
        DateTimeFormatter formatter = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        }
        LocalDate start = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            start = LocalDate.parse(startDate, formatter);
        }

        for (int i = 1; i <= 10; i++) {
            LocalDate newDate = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                newDate = start.plusDays(i);
            }
            String formattedDate = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                formattedDate = newDate.format(formatter);
            }
            daysList.add(new Day(formattedDate, new HashMap<>())); // Empty notes initially
        }

        return daysList;
    }

}
