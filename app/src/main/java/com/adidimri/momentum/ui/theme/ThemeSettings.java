package com.adidimri.momentum.ui.theme;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Remembers whether the user chose light or dark mode and applies it app-wide.
 *
 * <p>Until the user picks one, the app follows the system setting.
 */
public final class ThemeSettings {

    static final String PREFS_NAME = "settings";
    static final String KEY_NIGHT_MODE = "night_mode";

    private ThemeSettings() {
    }

    /** Applies the saved choice. Call once at startup, before any activity is created. */
    public static void applySavedMode(@NonNull Context context) {
        AppCompatDelegate.setDefaultNightMode(savedMode(context));
    }

    /** One of {@link AppCompatDelegate#MODE_NIGHT_YES}, {@code NO} or {@code FOLLOW_SYSTEM}. */
    public static int savedMode(@NonNull Context context) {
        return prefs(context).getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    /** Saves the choice and applies it. AppCompat recreates open activities in the new mode. */
    public static void setDarkMode(@NonNull Context context, boolean dark) {
        int mode = dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        prefs(context).edit().putInt(KEY_NIGHT_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    /** Whether the given (activity) context is currently drawn in dark mode. */
    public static boolean isDarkModeActive(@NonNull Context context) {
        int nightMask = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightMask == Configuration.UI_MODE_NIGHT_YES;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
