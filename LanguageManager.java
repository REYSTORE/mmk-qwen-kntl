package com.keyboardgaul.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

public class LanguageManager {
    private final Context context;
    private final SharedPreferences preferences;
    private final Map<String, String> formalToSlang = new HashMap<>();
    private final Map<String, String> slangToFormal = new HashMap<>();
    private final Map<String, String> typoFix = new HashMap<>();
    private boolean formalToSlangMode = true;

    public LanguageManager(Context context) {
        this.context = context.getApplicationContext();
        preferences = this.context.getSharedPreferences("prefs", Context.MODE_PRIVATE);
        formalToSlangMode = preferences.getBoolean("formal_to_slang_mode", true);
        loadDictionary();
    }

    private void loadDictionary() {
        try (InputStream input = context.getAssets().open("dictionaries/id.json");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            JSONObject json = new JSONObject(output.toString(StandardCharsets.UTF_8.name()));
            readMap(json.getJSONObject("formal_to_slang"), formalToSlang);
            readMap(json.getJSONObject("slang_to_formal"), slangToFormal);
            JSONObject typo = json.getJSONObject("typo_fix");
            readMap(typo.getJSONObject("formal"), typoFix);
            readMap(typo.getJSONObject("slang"), typoFix);
        } catch (Exception error) {
            error.printStackTrace();
        }
    }

    private void readMap(JSONObject source, Map<String, String> target) throws Exception {
        Iterator<String> keys = source.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            target.put(key.toLowerCase(Locale.ROOT), source.getString(key));
        }
    }

    public String convert(String word) {
        String key = word.toLowerCase(Locale.ROOT);
        String result = formalToSlangMode
                ? formalToSlang.get(key)
                : slangToFormal.get(key);
        if (result == null) return word;
        if (!word.isEmpty() && Character.isUpperCase(word.charAt(0))) {
            return result.substring(0, 1).toUpperCase(Locale.ROOT) + result.substring(1);
        }
        return result;
    }

    public void toggleDirection() {
        formalToSlangMode = !formalToSlangMode;
        preferences.edit().putBoolean("formal_to_slang_mode", formalToSlangMode).apply();
    }

    public String getDirectionLabel() {
        return formalToSlangMode ? "Formal → Gaul" : "Gaul → Formal";
    }

    public String fixTypo(String word) {
        String fixed = typoFix.get(word.toLowerCase(Locale.ROOT));
        return fixed == null ? word : fixed;
    }

    public boolean isAutoCorrectEnabled() {
        return preferences.getBoolean("autocorrect", true);
    }

    public void setAutoCorrectEnabled(boolean enabled) {
        preferences.edit().putBoolean("autocorrect", enabled).apply();
    }
}
