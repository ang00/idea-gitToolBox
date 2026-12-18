package com.local.gittoolbox.core;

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
            return "just now";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return plural(minutes, "minute") + " ago";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return plural(hours, "hour") + " ago";
        }
        long days = hours / 24;
        if (days < 30) {
            return plural(days, "day") + " ago";
        }
        long months = days / 30;
        if (months < 12) {
            return plural(months, "month") + " ago";
        }
        long years = days / 365;
        return plural(Math.max(1, years), "year") + " ago";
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

    private static String plural(long value, String unit) {
        return value + " " + unit + (value == 1 ? "" : "s");
    }
}
