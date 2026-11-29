package com.adidimri.momentum.data.local;

import androidx.room.TypeConverter;

import java.time.LocalDate;

/**
 * Room type converters.
 *
 * <p>Dates are stored as ISO-8601 strings ({@code yyyy-MM-dd}). That format is locale
 * independent and sorts lexicographically in chronological order, so SQL {@code ORDER BY date}
 * works without any parsing.
 */
public final class Converters {

    private Converters() {
    }

    @TypeConverter
    public static String fromLocalDate(LocalDate date) {
        return date == null ? null : date.toString();
    }

    @TypeConverter
    public static LocalDate toLocalDate(String value) {
        return value == null ? null : LocalDate.parse(value);
    }
}
