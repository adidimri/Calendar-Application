package com.stacktips.calendar.utils;

import android.graphics.Color;

import com.stacktips.view.DayDecorator;
import com.stacktips.view.DayView;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DisabledColorDecorator implements DayDecorator {

    private Map<String, String> dateColors = new HashMap<>();

    public DisabledColorDecorator(Map<String, String> dateColor) {
        this.dateColors = dateColor;
    }

    @Override
    public void decorate(DayView dayView) {
        SimpleDateFormat dateAsSimpleDateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String selectedDate = String.format(dateAsSimpleDateFormat.format(dayView.getDate()));
        int color = Color.TRANSPARENT;
        if (dateColors.containsKey(selectedDate)){
            color = Color.parseColor(dateColors.get(selectedDate));
        }
        dayView.setBackgroundColor(color);
    }

    public void setDateColors(Map<String, String> dateColors) {
        this.dateColors = dateColors;
    }
}