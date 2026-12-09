package com.keyboardgaul.app;

import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        StatsManager stats = StatsManager.get(this);
        stats.refresh();
        TextView statsText = findViewById(R.id.stats_text);
        statsText.setText("⌨️ " + stats.keys + " ketikan  •  📝 " + stats.words + " kata");

        LanguageManager languageManager = new LanguageManager(this);
        Switch autoCorrect = findViewById(R.id.sw_autocorrect);
        autoCorrect.setChecked(languageManager.isAutoCorrectEnabled());
        autoCorrect.setOnCheckedChangeListener((button, checked) ->
                languageManager.setAutoCorrectEnabled(checked));

        findViewById(R.id.btn_wrapped).setOnClickListener(view ->
                startActivity(new android.content.Intent(this, WrappedActivity.class)));
    }
}
