package com.pocketide.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class ThemeManager {
    private static final String PREF = "pocketide_ui_prefs";
    public static final int MODE_DARK = 0;
    public static final int MODE_LIGHT = 1;
    public static final int MODE_SYSTEM = 2;

    public static void applySavedTheme(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        int mode = sp.getInt("theme_mode", MODE_DARK);
        if (mode == MODE_LIGHT) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else if (mode == MODE_SYSTEM) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
    }

    public static void setThemeMode(Context ctx, int mode) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt("theme_mode", mode).apply();
        applySavedTheme(ctx);
    }

    public static int getThemeMode(Context ctx) {
        return ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt("theme_mode", MODE_DARK);
    }

    public static boolean isAmoled(Context ctx) {
        return ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getBoolean("amoled", false);
    }

    public static void setAmoled(Context ctx, boolean enabled) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putBoolean("amoled", enabled).apply();
    }

    public static int getEditorFontSize(Context ctx) {
        return ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt("editor_font", 14);
    }

    public static void setEditorFontSize(Context ctx, int sp) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt("editor_font", sp).apply();
    }

    public static boolean isWordWrap(Context ctx) {
        return ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getBoolean("word_wrap", true);
    }

    public static void setWordWrap(Context ctx, boolean wrap) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putBoolean("word_wrap", wrap).apply();
    }
}
