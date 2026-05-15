package com.example.embun.util;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public final class DateUtils {

    private static final Locale ID = new Locale("id", "ID");
    public static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter ISO_YEAR_MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    private DateUtils() {}

    public static String today() {
        return LocalDate.now().format(ISO_DATE);
    }

    public static String currentYearMonth() {
        return YearMonth.now().format(ISO_YEAR_MONTH);
    }

    public static LocalDate parse(String iso) {
        return LocalDate.parse(iso, ISO_DATE);
    }

    public static String format(LocalDate date) {
        return date.format(ISO_DATE);
    }

    public static String yearMonthOf(String iso) {
        return iso.substring(0, 7);
    }

    /** "Rabu, 13 Mei 2026" */
    public static String formatLongIndonesian(LocalDate date) {
        String dayName = date.getDayOfWeek().getDisplayName(TextStyle.FULL, ID);
        String monthName = date.getMonth().getDisplayName(TextStyle.FULL, ID);
        return capitalize(dayName) + ", " + date.getDayOfMonth() + " " + capitalize(monthName) + " " + date.getYear();
    }

    /** "13 Mei 2026" */
    public static String formatShortIndonesian(LocalDate date) {
        String monthName = date.getMonth().getDisplayName(TextStyle.FULL, ID);
        return date.getDayOfMonth() + " " + capitalize(monthName) + " " + date.getYear();
    }

    /** "Mei 2026" */
    public static String formatMonthYearIndonesian(YearMonth ym) {
        String monthName = ym.getMonth().getDisplayName(TextStyle.FULL, ID);
        return capitalize(monthName) + " " + ym.getYear();
    }

    public static YearMonth parseYearMonth(String yearMonth) {
        return YearMonth.parse(yearMonth, ISO_YEAR_MONTH);
    }

    public static boolean isFuture(LocalDate date) {
        return date.isAfter(LocalDate.now());
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase(ID);
    }
}
