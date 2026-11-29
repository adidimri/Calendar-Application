package com.adidimri.momentum.domain;

import androidx.annotation.NonNull;

import com.adidimri.momentum.data.local.DailyScore;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Turns per-day task scores into a running "momentum" value for every calendar day.
 *
 * <p>Walking the days in chronological order, starting from {@code m = 0}:
 * <ol>
 *   <li><b>Decay</b>: momentum moves one step towards zero ({@code m > 0 ? m - 1 : m < 0 ? m + 1 : 0}).</li>
 *   <li><b>Accumulate</b>: the day's total score is added.</li>
 *   <li><b>Clamp</b>: the result is limited to {@code [-MAX_MOMENTUM, MAX_MOMENTUM]}.</li>
 * </ol>
 *
 * <p>Days without any tasks still decay, so a good streak fades if you stop logging, and a bad
 * streak needs several good days to recover. After the last logged day the calculation keeps
 * going until momentum has decayed back to zero, so the calendar shows the trend fading out.
 *
 * <p>The class is pure Java with no Android dependencies, which keeps it fast to unit test.
 */
public final class MomentumCalculator {

    public static final int MAX_MOMENTUM = 10;

    private MomentumCalculator() {
    }

    /**
     * @param dailyScores per-day totals, in any order; duplicate dates are summed.
     * @return momentum for every day from the first logged day until momentum returns to zero.
     *     Days whose momentum is zero are included between the first and last logged day.
     */
    @NonNull
    public static Map<LocalDate, Integer> calculate(@NonNull List<DailyScore> dailyScores) {
        if (dailyScores.isEmpty()) {
            return Collections.emptyMap();
        }

        NavigableMap<LocalDate, Integer> totals = new TreeMap<>();
        for (DailyScore score : dailyScores) {
            totals.merge(score.getDate(), score.getTotal(), Integer::sum);
        }

        Map<LocalDate, Integer> momentum = new HashMap<>();
        LocalDate day = totals.firstKey();
        LocalDate lastLoggedDay = totals.lastKey();
        int current = 0;

        while (!day.isAfter(lastLoggedDay) || current != 0) {
            current = decay(current);
            current = clamp(current + totals.getOrDefault(day, 0));
            momentum.put(day, current);
            day = day.plusDays(1);
        }
        return momentum;
    }

    static int decay(int value) {
        return value - Integer.signum(value);
    }

    static int clamp(int value) {
        return Math.max(-MAX_MOMENTUM, Math.min(MAX_MOMENTUM, value));
    }
}
