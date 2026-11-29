package com.stacktips.view;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.text.DateFormatSymbols;
import java.util.Locale;

public class WeekdayLabelTest {

    @Test
    public void english_isUppercasedAsIs() {
        assertEquals("SUN", CustomCalendarView.shortWeekdayLabel("Sun", Locale.ENGLISH));
    }

    @Test
    public void hebrew_dropsTheDayPrefix() {
        assertEquals("א׳", CustomCalendarView.shortWeekdayLabel("יום א׳", new Locale("iw")));
    }

    @Test
    public void allAvailableLocales_produceALabelWithoutThrowing() {
        // Regression: the original code called split(" ")[1] on any label longer than three
        // characters, which crashed for locales such as German ("So.") variants or French.
        for (Locale locale : Locale.getAvailableLocales()) {
            String[] weekdays = new DateFormatSymbols(locale).getShortWeekdays();
            for (int i = 1; i < weekdays.length; i++) {
                CustomCalendarView.shortWeekdayLabel(weekdays[i], locale);
            }
        }
    }
}
