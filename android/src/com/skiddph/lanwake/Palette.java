package com.skiddph.lanwake;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;

/** App colors for light and dark mode. */
final class Palette {
    final boolean dark;
    final int bg, surface, surfaceAlt, stroke, text, textMuted;
    final int accent, onAccent, accentSoft, accentText, warn, danger, ripple;

    private Palette(boolean dark) {
        this.dark = dark;
        if (dark) {
            bg = Color.parseColor("#0D1014");
            surface = Color.parseColor("#161A20");
            surfaceAlt = Color.parseColor("#1E232B");
            stroke = Color.parseColor("#2A303A");
            text = Color.parseColor("#ECEFF3");
            textMuted = Color.parseColor("#98A1AE");
            accent = Color.parseColor("#2DD4A0");
            onAccent = Color.parseColor("#04241A");
            accentSoft = Color.parseColor("#14382D");
            accentText = Color.parseColor("#5EEAC0");
            warn = Color.parseColor("#F5B44A");
            danger = Color.parseColor("#F87171");
            ripple = Color.parseColor("#33FFFFFF");
        } else {
            bg = Color.parseColor("#F3F5F7");
            surface = Color.parseColor("#FFFFFF");
            surfaceAlt = Color.parseColor("#EEF1F4");
            stroke = Color.parseColor("#E1E5EA");
            text = Color.parseColor("#0F1720");
            textMuted = Color.parseColor("#667080");
            accent = Color.parseColor("#0FAF7E");
            onAccent = Color.WHITE;
            accentSoft = Color.parseColor("#DDF5EC");
            accentText = Color.parseColor("#0A8A63");
            warn = Color.parseColor("#D9861A");
            danger = Color.parseColor("#DC3B3B");
            ripple = Color.parseColor("#1F000000");
        }
    }

    static boolean isNight(Context c) {
        int mode = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    static Palette of(Context c) {
        return new Palette(isNight(c));
    }

    static int withAlpha(int color, float alpha) {
        return Color.argb(Math.round(alpha * 255), Color.red(color), Color.green(color), Color.blue(color));
    }
}
