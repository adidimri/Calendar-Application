package com.adidimri.momentum.ui.main;

import android.graphics.Color;

import androidx.annotation.NonNull;

import com.adidimri.momentum.util.DateConversions;
import com.stacktips.view.DayDecorator;
import com.stacktips.view.DayView;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

/** Paints each calendar day according to its momentum value. */
final class MomentumDayDecorator implements DayDecorator {

    private Map<LocalDate, Integer> momentumByDay = Collections.emptyMap();

    void setMomentum(@NonNull Map<LocalDate, Integer> momentumByDay) {
        this.momentumByDay = momentumByDay;
    }

    @Override
    public void decorate(DayView dayView) {
        if (dayView.getDate() == null) {
            return;
        }
        LocalDate day = DateConversions.toLocalDate(dayView.getDate());
        Integer momentum = momentumByDay.get(day);
        if (momentum == null || momentum == 0) {
            return;
        }
        dayView.setBackgroundColor(MomentumColors.colorFor(momentum));
        if (MomentumColors.needsLightText(momentum)) {
            dayView.setTextColor(Color.WHITE);
        }
    }
}
