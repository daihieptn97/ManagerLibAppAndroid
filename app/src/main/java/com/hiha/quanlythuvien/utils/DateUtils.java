package com.hiha.quanlythuvien.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DateUtils {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public static String formatDate(long timestamp) {
        if (timestamp == 0) return "---";
        return DATE_FORMAT.format(new Date(timestamp));
    }

    public static String formatDateTime(long timestamp) {
        if (timestamp == 0) return "---";
        return DATETIME_FORMAT.format(new Date(timestamp));
    }

    public static long addDays(long timestamp, int days) {
        return timestamp + TimeUnit.DAYS.toMillis(days);
    }

    public static long daysOverdue(long dueDate) {
        long now = System.currentTimeMillis();
        if (now <= dueDate) return 0;
        return TimeUnit.MILLISECONDS.toDays(now - dueDate);
    }

    public static double calculatePenalty(long dueDate, double penaltyPerDay) {
        long overdueDays = daysOverdue(dueDate);
        return overdueDays * penaltyPerDay;
    }

    public static boolean isOverdue(long dueDate) {
        return System.currentTimeMillis() > dueDate;
    }
}
