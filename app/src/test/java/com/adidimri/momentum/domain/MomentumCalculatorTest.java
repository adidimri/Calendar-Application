package com.adidimri.momentum.domain;

import static com.google.common.truth.Truth.assertThat;

import com.adidimri.momentum.data.local.DailyScore;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MomentumCalculatorTest {

    private static final LocalDate DAY_1 = LocalDate.of(2026, 3, 1);

    private static DailyScore score(int dayOffset, int total) {
        return new DailyScore(DAY_1.plusDays(dayOffset), total);
    }

    private static int momentumOn(Map<LocalDate, Integer> momentum, int dayOffset) {
        return momentum.getOrDefault(DAY_1.plusDays(dayOffset), 0);
    }

    @Test
    public void noScores_producesEmptyMap() {
        assertThat(MomentumCalculator.calculate(Collections.emptyList())).isEmpty();
    }

    @Test
    public void singlePositiveDay_decaysOnePerDayBackToZero() {
        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(List.of(score(0, 4)));

        assertThat(momentumOn(momentum, 0)).isEqualTo(4);
        assertThat(momentumOn(momentum, 1)).isEqualTo(3);
        assertThat(momentumOn(momentum, 2)).isEqualTo(2);
        assertThat(momentumOn(momentum, 3)).isEqualTo(1);
        assertThat(momentumOn(momentum, 4)).isEqualTo(0);
        // The calculation stops once momentum is back to zero.
        assertThat(momentum).hasSize(5);
    }

    @Test
    public void negativeDay_decaysTowardsZeroFromBelow() {
        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(List.of(score(0, -3)));

        assertThat(momentumOn(momentum, 0)).isEqualTo(-3);
        assertThat(momentumOn(momentum, 1)).isEqualTo(-2);
        assertThat(momentumOn(momentum, 2)).isEqualTo(-1);
        assertThat(momentumOn(momentum, 3)).isEqualTo(0);
    }

    @Test
    public void consecutiveGoodDays_buildMomentum() {
        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(
                List.of(score(0, 3), score(1, 3), score(2, 3)));

        // 3 -> (3-1)+3=5 -> (5-1)+3=7
        assertThat(momentumOn(momentum, 0)).isEqualTo(3);
        assertThat(momentumOn(momentum, 1)).isEqualTo(5);
        assertThat(momentumOn(momentum, 2)).isEqualTo(7);
    }

    @Test
    public void momentumIsClampedToMax() {
        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(
                List.of(score(0, 10), score(1, 10)));

        assertThat(momentumOn(momentum, 0)).isEqualTo(10);
        assertThat(momentumOn(momentum, 1)).isEqualTo(10);
    }

    @Test
    public void momentumIsClampedToMin() {
        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(List.of(score(0, -25)));

        assertThat(momentumOn(momentum, 0)).isEqualTo(-MomentumCalculator.MAX_MOMENTUM);
    }

    @Test
    public void gapsBetweenLoggedDays_stillDecay() {
        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(
                List.of(score(0, 6), score(4, 1)));

        // 6, 5, 4, 3 (gap days), then (3-1)+1 = 3
        assertThat(momentumOn(momentum, 1)).isEqualTo(5);
        assertThat(momentumOn(momentum, 3)).isEqualTo(3);
        assertThat(momentumOn(momentum, 4)).isEqualTo(3);
    }

    @Test
    public void goodDayAfterBadStreak_recoversGradually() {
        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(
                List.of(score(0, -8), score(1, 5)));

        // (-8+1)+5 = -2: one good day does not erase a bad streak.
        assertThat(momentumOn(momentum, 1)).isEqualTo(-2);
    }

    @Test
    public void inputOrderDoesNotMatter_andDuplicateDatesAreSummed() {
        List<DailyScore> shuffled = Arrays.asList(score(2, 1), score(0, 2), score(0, 3));

        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(shuffled);

        assertThat(momentumOn(momentum, 0)).isEqualTo(5);
        assertThat(momentumOn(momentum, 1)).isEqualTo(4);
        assertThat(momentumOn(momentum, 2)).isEqualTo(4);
    }

    @Test
    public void zeroScoreDay_isIncludedWithZeroMomentum() {
        Map<LocalDate, Integer> momentum = MomentumCalculator.calculate(List.of(score(0, 0)));

        assertThat(momentum).containsExactly(DAY_1, 0);
    }

    @Test
    public void decayAndClampHelpers() {
        assertThat(MomentumCalculator.decay(5)).isEqualTo(4);
        assertThat(MomentumCalculator.decay(-5)).isEqualTo(-4);
        assertThat(MomentumCalculator.decay(0)).isEqualTo(0);
        assertThat(MomentumCalculator.clamp(11)).isEqualTo(10);
        assertThat(MomentumCalculator.clamp(-11)).isEqualTo(-10);
        assertThat(MomentumCalculator.clamp(7)).isEqualTo(7);
    }
}
