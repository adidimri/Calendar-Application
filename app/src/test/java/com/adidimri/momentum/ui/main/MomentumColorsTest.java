package com.adidimri.momentum.ui.main;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

public class MomentumColorsTest {

    private static int alpha(int color) {
        return color >>> 24;
    }

    private static int rgb(int color) {
        return color & 0xFFFFFF;
    }

    @Test
    public void zero_isTransparent() {
        assertThat(MomentumColors.colorFor(0)).isEqualTo(0);
    }

    @Test
    public void positive_isGreen_negative_isRed() {
        assertThat(rgb(MomentumColors.colorFor(3))).isEqualTo(MomentumColors.POSITIVE_RGB);
        assertThat(rgb(MomentumColors.colorFor(-3))).isEqualTo(MomentumColors.NEGATIVE_RGB);
    }

    @Test
    public void opacityGrowsWithMagnitude() {
        assertThat(alpha(MomentumColors.colorFor(10))).isEqualTo(255);
        assertThat(alpha(MomentumColors.colorFor(-10))).isEqualTo(255);
        assertThat(alpha(MomentumColors.colorFor(5))).isEqualTo(128);
        assertThat(alpha(MomentumColors.colorFor(1))).isLessThan(alpha(MomentumColors.colorFor(2)));
    }

    @Test
    public void valuesOutsideRange_areClamped() {
        assertThat(MomentumColors.colorFor(50)).isEqualTo(MomentumColors.colorFor(10));
        assertThat(MomentumColors.colorFor(-50)).isEqualTo(MomentumColors.colorFor(-10));
    }
}
