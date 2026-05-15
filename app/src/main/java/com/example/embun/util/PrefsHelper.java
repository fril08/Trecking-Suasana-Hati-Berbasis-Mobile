package com.example.embun.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class PrefsHelper {

    private static final String PREFS_NAME = "embun_prefs";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_LAST_OPEN = "last_open_timestamp";

    private PrefsHelper() {}

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isOnboardingCompleted(Context context) {
        return prefs(context).getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }

    public static void setOnboardingCompleted(Context context, boolean completed) {
        prefs(context).edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply();
    }

    public static int getThemeMode(Context context) {
        return prefs(context).getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public static void setThemeMode(Context context, int mode) {
        prefs(context).edit().putInt(KEY_THEME_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public static long getLastOpenTimestamp(Context context) {
        return prefs(context).getLong(KEY_LAST_OPEN, 0L);
    }

    public static void setLastOpenTimestamp(Context context, long timestamp) {
        prefs(context).edit().putLong(KEY_LAST_OPEN, timestamp).apply();
    }
}
