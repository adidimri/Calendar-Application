package com.adidimri.momentum.ui.main;

import androidx.annotation.ColorInt;

import com.adidimri.momentum.domain.MomentumCalculator;

/**
 * Maps a momentum value to a calendar cell background: green for positive, red for negative,
 * with opacity proportional to |momentum|. Zero is fully transparent.
 */
public final class MomentumColors {

    @ColorInt
    static final int POSITIVE_RGB = 0x2E7D32;
    @ColorInt
    static final int NEGATIVE_RGB = 0xC62828;

    private MomentumColors() {
    }

    @ColorInt
    public static int colorFor(int momentum) {
        int clamped = Math.max(-MomentumCalculator.MAX_MOMENTUM,
                Math.min(MomentumCalculator.MAX_MOMENTUM, momentum));
        if (clamped == 0) {
            return 0x00000000;
        }
        int alpha = Math.round(Math.abs(clamped) * 255f / MomentumCalculator.MAX_MOMENTUM);
        int rgb = clamped > 0 ? POSITIVE_RGB : NEGATIVE_RGB;
        return (alpha << 24) | rgb;
    }

    /** Whether text drawn on top of {@link #colorFor(int)} should be light for contrast. */
    public static boolean needsLightText(int momentum) {
        return Math.abs(momentum) >= 6;
    }
}
