package com.local.gittoolbox.core;

import com.local.gittoolbox.GitToolBoxBundle;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class DateText {
    private DateText() {
    }

    public static String relative(long timeMillis, long nowMillis) {
        long diff = Math.max(0, nowMillis - timeMillis);
        long seconds = diff / 1000L;
        if (seconds < 60) {
            return GitToolBoxBundle.message("date.justNow");
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return ago(minutes, "date.oneMinuteAgo", "date.minutesAgo");
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return ago(hours, "date.oneHourAgo", "date.hoursAgo");
        }
        long days = hours / 24;
        if (days < 30) {
            return ago(days, "date.oneDayAgo", "date.daysAgo");
        }
        long months = days / 30;
        if (months < 12) {
            return ago(months, "date.oneMonthAgo", "date.monthsAgo");
        }
        long years = Math.max(1, days / 365);
        return ago(years, "date.oneYearAgo", "date.yearsAgo");
    }

    public static String absolute(long timeMillis, String pattern) {
        String effective = pattern == null || pattern.isBlank() ? "yyyy-MM-dd HH:mm" : pattern;
        try {
            return DateTimeFormatter.ofPattern(effective)
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.ofEpochMilli(timeMillis));
        } catch (RuntimeException e) {
            return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                    .withZone(ZoneId.systemDefault())
                    .format(Instant.ofEpochMilli(timeMillis));
        }
    }

    private static String ago(long value, String oneKey, String manyKey) {
        return value == 1
                ? GitToolBoxBundle.message(oneKey)
                : GitToolBoxBundle.message(manyKey, value);
    }
}
