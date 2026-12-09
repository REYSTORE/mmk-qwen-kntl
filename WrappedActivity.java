package com.keyboardgaul.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.ViewFlipper;
import androidx.appcompat.app.AppCompatActivity;

public class WrappedActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wrapped);

        ViewFlipper flipper = findViewById(R.id.flipper);
        StatsManager stats = StatsManager.get(this);
        stats.refresh();

        addPage(flipper, "🎁", "Wrapped 2026", "SIAP?", "Ketuk layar buat lanjut");
        addPage(flipper, "⌨️", "Total Ketikan", String.valueOf(stats.keys),
                "Jari lu gak istirahat!");
        addPage(flipper, "📝", "Total Kata", String.valueOf(stats.words),
                "Mantap jiwa!");
        addPage(flipper, "🏆", "Selesai!", "GG", "Makasih sudah pakai Keyboard Gaul");

        findViewById(R.id.tap_area).setOnClickListener(view -> {
            if (flipper.getDisplayedChild() < flipper.getChildCount() - 1) {
                flipper.showNext();
            } else {
                finish();
            }
        });
    }

    private void addPage(ViewFlipper flipper, String emoji, String title,
                         String big, String subtitle) {
        View page = LayoutInflater.from(this)
                .inflate(R.layout.item_wrapped, flipper, false);
        ((TextView) page.findViewById(R.id.w_emoji)).setText(emoji);
        ((TextView) page.findViewById(R.id.w_title)).setText(title);
        ((TextView) page.findViewById(R.id.w_big)).setText(big);
        ((TextView) page.findViewById(R.id.w_sub)).setText(subtitle);
        flipper.addView(page);
    }
}
