package com.adidimri.momentum.util;

import androidx.annotation.NonNull;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Bridges the calendar widget (which speaks {@link Date}) and the rest of the app
 * (which uses {@link LocalDate}).
 */
public final class DateConversions {

    private DateConversions() {
    }

    @NonNull
    public static LocalDate toLocalDate(@NonNull Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    @NonNull
    public static Date toDate(@NonNull LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
