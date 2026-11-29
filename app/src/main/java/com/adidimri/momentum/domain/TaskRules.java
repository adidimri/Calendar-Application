package com.adidimri.momentum.domain;

import androidx.annotation.Nullable;

/** Validation rules for user input when creating or editing a task. */
public final class TaskRules {

    public static final int MIN_SCORE = -10;
    public static final int MAX_SCORE = 10;
    public static final int MAX_NAME_LENGTH = 40;

    private TaskRules() {
    }

    /**
     * Parses a score typed by the user.
     *
     * @return the score, or {@code null} if the input is not a whole number in
     *     [{@value #MIN_SCORE}, {@value #MAX_SCORE}]. A leading {@code +} is accepted.
     */
    @Nullable
    public static Integer parseScore(@Nullable String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        if (!trimmed.matches("[+-]?\\d{1,3}")) {
            return null;
        }
        int value = Integer.parseInt(trimmed);
        return value >= MIN_SCORE && value <= MAX_SCORE ? value : null;
    }

    /**
     * Normalises a task name typed by the user.
     *
     * @return the trimmed name, or {@code null} if it is blank or longer than
     *     {@value #MAX_NAME_LENGTH} characters.
     */
    @Nullable
    public static String normalizeName(@Nullable String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH) {
            return null;
        }
        return trimmed;
    }
}
