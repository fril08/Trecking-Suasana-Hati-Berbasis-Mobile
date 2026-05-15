package com.example.embun.util;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.example.embun.R;

import java.util.Arrays;
import java.util.List;

/**
 * Mapping between mood key (database string) and its color/icon/label resources.
 *
 * Mood keys are stable database values — do NOT translate them. Display labels
 * come from string resources.
 */
public final class MoodPalette {

    public static final String SENANG = "senang";
    public static final String TENANG = "tenang";
    public static final String BIASA = "biasa";
    public static final String LELAH = "lelah";
    public static final String CEMAS = "cemas";
    public static final String SEDIH = "sedih";
    public static final String MARAH = "marah";

    public static final List<String> ALL = Arrays.asList(
            SENANG, TENANG, BIASA, LELAH, CEMAS, SEDIH, MARAH
    );

    /**
     * Text color for labels rendered directly on top of a saturated mood swatch
     * (e.g. legend chips di Kalender, filter chip selected state di Pencarian).
     *
     * Hard-coded warm dark brown (#3D2C28) — identik dengan {@code embun_text_primary}
     * di light theme. Tidak menggunakan {@code R.color.embun_text_secondary} karena di
     * dark mode token tersebut (L ≈ 0.36) memiliki luminance terlalu dekat dengan
     * mayoritas warna mood (L 0.32–0.56) sehingga label nyaris invisible (kontras 1:1).
     *
     * Nilai 0xFF3D2C28 memberikan rasio kontras 4.6–9.2:1 terhadap seluruh mood swatch
     * di kedua tema, tanpa menambah token baru di {@code colors.xml}.
     */
    public static final int TEXT_ON_MOOD = 0xFF3D2C28;

    private MoodPalette() {}

    public static boolean isValid(String mood) {
        return mood != null && ALL.contains(mood);
    }

    @ColorRes
    public static int colorOf(String mood) {
        if (mood == null) return R.color.embun_text_tertiary;
        switch (mood) {
            case SENANG: return R.color.mood_senang;
            case TENANG: return R.color.mood_tenang;
            case BIASA:  return R.color.mood_biasa;
            case LELAH:  return R.color.mood_lelah;
            case CEMAS:  return R.color.mood_cemas;
            case SEDIH:  return R.color.mood_sedih;
            case MARAH:  return R.color.mood_marah;
            default:     return R.color.embun_text_tertiary;
        }
    }

    @StringRes
    public static int labelOf(String mood) {
        if (mood == null) return R.string.mood_biasa;
        switch (mood) {
            case SENANG: return R.string.mood_senang;
            case TENANG: return R.string.mood_tenang;
            case BIASA:  return R.string.mood_biasa;
            case LELAH:  return R.string.mood_lelah;
            case CEMAS:  return R.string.mood_cemas;
            case SEDIH:  return R.string.mood_sedih;
            case MARAH:  return R.string.mood_marah;
            default:     return R.string.mood_biasa;
        }
    }

    /**
     * Icon mapped per mood. Resource names follow ic_mood_<key>.xml.
     * Drawables created in Fase 2 — until then, may resolve to 0 if not yet
     * defined. Callers should null-check via {@link #hasIcon(String)}.
     */
    @DrawableRes
    public static int iconOf(String mood) {
        // Resolved by R.drawable at compile time; if a drawable is missing,
        // the build will fail before reaching here.
        if (mood == null) return 0;
        try {
            switch (mood) {
                case SENANG: return R.drawable.ic_mood_senang;
                case TENANG: return R.drawable.ic_mood_tenang;
                case BIASA:  return R.drawable.ic_mood_biasa;
                case LELAH:  return R.drawable.ic_mood_lelah;
                case CEMAS:  return R.drawable.ic_mood_cemas;
                case SEDIH:  return R.drawable.ic_mood_sedih;
                case MARAH:  return R.drawable.ic_mood_marah;
                default:     return 0;
            }
        } catch (Throwable t) {
            return 0;
        }
    }

    public static boolean hasIcon(String mood) {
        return iconOf(mood) != 0;
    }
}
