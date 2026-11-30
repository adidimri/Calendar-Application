package com.adidimri.momentum.data.local;

import androidx.annotation.NonNull;

import java.time.LocalDate;
import java.util.Objects;

/** Aggregated result row: the sum of all task scores recorded on one day. */
public final class DailyScore {

    @NonNull
    private final LocalDate date;
    private final int total;

    public DailyScore(@NonNull LocalDate date, int total) {
        this.date = date;
        this.total = total;
    }

    @NonNull
    public LocalDate getDate() {
        return date;
    }

    public int getTotal() {
        return total;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DailyScore)) return false;
        DailyScore other = (DailyScore) o;
        return total == other.total && date.equals(other.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, total);
    }

    @NonNull
    @Override
    public String toString() {
        return "DailyScore{" + date + "=" + total + '}';
    }
}
