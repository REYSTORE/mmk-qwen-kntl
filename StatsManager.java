package com.keyboardgaul.app;

import android.content.Context;
import android.content.SharedPreferences;

public class StatsManager {
    private static StatsManager instance;
    private final SharedPreferences preferences;
    public long keys;
    public long words;

    public static synchronized StatsManager get(Context context) {
        if (instance == null) {
            instance = new StatsManager(context.getApplicationContext());
        }
        return instance;
    }

    private StatsManager(Context context) {
        preferences = context.getSharedPreferences("stats", Context.MODE_PRIVATE);
        keys = preferences.getLong("keys", 0);
        words = preferences.getLong("words", 0);
    }

    public synchronized void onKey() {
        keys++;
        save();
    }

    public synchronized void onWord(String word) {
        if (word != null && word.length() >= 2) {
            words++;
            save();
        }
    }

    public synchronized void refresh() {
        keys = preferences.getLong("keys", 0);
        words = preferences.getLong("words", 0);
    }

    private void save() {
        preferences.edit()
                .putLong("keys", keys)
                .putLong("words", words)
                .apply();
    }
}
