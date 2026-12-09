package com.keyboardgaul.app;

import android.inputmethodservice.InputMethodService;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

public class KeyboardService extends InputMethodService
        implements KeyboardView.OnKeyboardActionListener {

    private KeyboardView keyboardView;
    private Keyboard keyboard;
    private LanguageManager languageManager;
    private StatsManager statsManager;
    private final StringBuilder currentWord = new StringBuilder();
    private boolean caps = false;
    private boolean symbolsMode = false;

    @Override
    public void onCreate() {
        super.onCreate();
        languageManager = new LanguageManager(this);
        statsManager = StatsManager.get(this);
    }

    @Override
    public View onCreateInputView() {
        keyboardView = (KeyboardView) getLayoutInflater()
                .inflate(R.layout.keyboard_view_container, null);
        showKeyboard(false);
        keyboardView.setOnKeyboardActionListener(this);
        return keyboardView;
    }

    private void showKeyboard(boolean symbols) {
        symbolsMode = symbols;
        keyboard = new Keyboard(this, symbols ? R.xml.symbols : R.xml.qwerty);
        keyboardView.setKeyboard(keyboard);
        keyboardView.setPreviewEnabled(true);
    }

    @Override
    public void onStartInput(EditorInfo attribute, boolean restarting) {
        super.onStartInput(attribute, restarting);
        currentWord.setLength(0);
        caps = false;
        symbolsMode = false;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (keyboardView != null) {
            showKeyboard(false);
        }
    }

    @Override
    public void onKey(int primaryCode, int[] keyCodes) {
        InputConnection connection = getCurrentInputConnection();
        if (connection == null) return;

        if (primaryCode == Keyboard.KEYCODE_DELETE) {
            connection.deleteSurroundingText(1, 0);
            if (currentWord.length() > 0) {
                currentWord.deleteCharAt(currentWord.length() - 1);
            }
            return;
        }

        if (primaryCode == Keyboard.KEYCODE_SHIFT) {
            caps = !caps;
            keyboard.setShifted(caps);
            keyboardView.invalidateAllKeys();
            return;
        }

        if (primaryCode == Keyboard.KEYCODE_MODE_CHANGE) {
            showKeyboard(!symbolsMode);
            return;
        }

        if (primaryCode == Keyboard.KEYCODE_DONE) {
            connection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            connection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            currentWord.setLength(0);
            return;
        }

        if (primaryCode == -103) {
            convertCurrentWord(connection);
            return;
        }

        if (primaryCode == 32) {
            handleSpace(connection);
            return;
        }

        char value = (char) primaryCode;
        if (Character.isLetter(value) && caps) {
            value = Character.toUpperCase(value);
            caps = false;
            keyboard.setShifted(false);
            keyboardView.invalidateAllKeys();
        }

        connection.commitText(String.valueOf(value), 1);
        if (Character.isLetterOrDigit(value)) {
            currentWord.append(Character.toLowerCase(value));
        } else {
            currentWord.setLength(0);
        }
        statsManager.onKey();
    }

    private void convertCurrentWord(InputConnection connection) {
        String word = currentWord.toString();
        if (word.isEmpty()) return;

        String converted = languageManager.convert(word);
        if (!converted.equals(word)) {
            connection.deleteSurroundingText(word.length(), 0);
            connection.commitText(converted, 1);
            currentWord.setLength(0);
            currentWord.append(converted.toLowerCase());
        }
    }

    private void handleSpace(InputConnection connection) {
        String word = currentWord.toString();
        if (!word.isEmpty()) {
            if (languageManager.isAutoCorrectEnabled()) {
                String fixed = languageManager.fixTypo(word);
                if (!fixed.equals(word)) {
                    connection.deleteSurroundingText(word.length(), 0);
                    connection.commitText(fixed, 1);
                }
            }
            statsManager.onWord(word);
            currentWord.setLength(0);
        }
        connection.commitText(" ", 1);
        if (!symbolsMode && keyboard != null) {
            caps = true;
            keyboard.setShifted(true);
            keyboardView.invalidateAllKeys();
        }
    }

    @Override public void onPress(int primaryCode) { }
    @Override public void onRelease(int primaryCode) { }
    @Override public void onText(CharSequence text) { }
    @Override public void swipeLeft() { }
    @Override public void swipeRight() { }
    @Override public void swipeDown() { }
    @Override public void swipeUp() { }
}
