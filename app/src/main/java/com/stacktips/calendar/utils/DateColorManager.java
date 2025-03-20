package com.stacktips.calendar.utils;

public class DateColorManager {
    public static String getHexColor(int value) {
        if (value < -10 || value > 10) {
            throw new IllegalArgumentException("Value must be between -10 and 10");
        }

        if (value == 0) {
            return "#00000000";
        }

        int alpha = (int) ((Math.abs(value) / 10.0) * 255);
        int red = value < 0 ? 255 : 0;
        int green = value > 0 ? 255 : 0;
        int blue = 0;

        return String.format("#%02X%02X%02X%02X", alpha, red, green, blue);
    }
}
