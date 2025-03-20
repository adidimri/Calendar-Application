package com.stacktips.calendar.utils;

import android.graphics.Color;

import com.stacktips.view.DayDecorator;
import com.stacktips.view.DayView;
import com.stacktips.view.utils.CalendarUtils;

public class DisabledColorDecorator implements DayDecorator {

    @Override
    public void decorate(DayView dayView) {
        if (CalendarUtils.isPastDay(dayView.getDate())) {
            int color = Color.parseColor("#FF0000");
            dayView.setBackgroundColor(color);
        }
    }
}