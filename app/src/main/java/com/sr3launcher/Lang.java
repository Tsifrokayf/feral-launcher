package com.sr3launcher;

import android.content.Context;

import java.util.Locale;

/** Runtime language switcher (Auto / English / Russian) without external dependencies. */
final class Lang {
    static final String AUTO = "auto";
    static final String EN = "en";
    static final String RU = "ru";

    private static final String PREFS = "lang";
    private static final String KEY = "mode";

    private static volatile String mode = AUTO;
    private static volatile boolean ru = defaultRu();

    private Lang() { }

    private static boolean defaultRu() {
        try {
            return "ru".equalsIgnoreCase(Locale.getDefault().getLanguage());
        } catch (Throwable t) {
            return false;
        }
    }

    static void init(Context c) {
        if (c == null) return;
        String m = c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, AUTO);
        apply(m);
    }

    static String mode() {
        return mode;
    }

    static void setMode(Context c, String m) {
        if (!EN.equals(m) && !RU.equals(m)) m = AUTO;
        if (c != null) {
            c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, m).apply();
        }
        apply(m);
    }

    private static void apply(String m) {
        mode = (EN.equals(m) || RU.equals(m)) ? m : AUTO;
        ru = RU.equals(mode) || (AUTO.equals(mode) && defaultRu());
    }

    static boolean isRu() {
        return ru;
    }

    /** Returns Russian or English string based on the active language. */
    static String t(String ruText, String enText) {
        return ru ? ruText : enText;
    }

    /** Short badge text for the language button in the header. */
    static String badge() {
        if (AUTO.equals(mode)) return "Auto (" + (ru ? "RU" : "EN") + ")";
        return ru ? "RU" : "EN";
    }
}
