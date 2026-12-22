package com.pocketide.app.util;

import android.content.Context;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class LocaleManager {
    private static final String PREF = "pocketide_ui_prefs";

    public static void setLanguage(Context ctx, String langCode) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("lang", langCode).apply();
        LocaleListCompat locales = LocaleListCompat.forLanguageTags(langCode);
        AppCompatDelegate.setApplicationLocales(locales);
    }

    public static String getLanguage(Context ctx) {
        return ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("lang", "en");
    }
}
