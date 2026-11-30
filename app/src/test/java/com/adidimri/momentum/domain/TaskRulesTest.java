package com.adidimri.momentum.domain;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

public class TaskRulesTest {

    @Test
    public void parseScore_acceptsValuesInRange() {
        assertThat(TaskRules.parseScore("0")).isEqualTo(0);
        assertThat(TaskRules.parseScore("10")).isEqualTo(10);
        assertThat(TaskRules.parseScore("-10")).isEqualTo(-10);
        assertThat(TaskRules.parseScore("+7")).isEqualTo(7);
        assertThat(TaskRules.parseScore("  -3 ")).isEqualTo(-3);
    }

    @Test
    public void parseScore_rejectsOutOfRange() {
        assertThat(TaskRules.parseScore("11")).isNull();
        assertThat(TaskRules.parseScore("-11")).isNull();
        assertThat(TaskRules.parseScore("999")).isNull();
    }

    @Test
    public void parseScore_rejectsNonIntegers() {
        assertThat(TaskRules.parseScore(null)).isNull();
        assertThat(TaskRules.parseScore("")).isNull();
        assertThat(TaskRules.parseScore("abc")).isNull();
        assertThat(TaskRules.parseScore("2.5")).isNull();
        assertThat(TaskRules.parseScore("--1")).isNull();
        assertThat(TaskRules.parseScore("99999999999")).isNull();
    }

    @Test
    public void normalizeName_trimsWhitespace() {
        assertThat(TaskRules.normalizeName("  Workout ")).isEqualTo("Workout");
    }

    @Test
    public void normalizeName_allowsNumericNames() {
        // Regression: the old adapter mangled a task named "5" when its score was set to 5.
        assertThat(TaskRules.normalizeName("5")).isEqualTo("5");
    }

    @Test
    public void normalizeName_rejectsBlankOrTooLong() {
        assertThat(TaskRules.normalizeName(null)).isNull();
        assertThat(TaskRules.normalizeName("   ")).isNull();
        assertThat(TaskRules.normalizeName("x".repeat(TaskRules.MAX_NAME_LENGTH + 1))).isNull();
        assertThat(TaskRules.normalizeName("x".repeat(TaskRules.MAX_NAME_LENGTH))).isNotNull();
    }
}
