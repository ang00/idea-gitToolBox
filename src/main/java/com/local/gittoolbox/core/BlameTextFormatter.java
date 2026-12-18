package com.local.gittoolbox.core;

import com.local.gittoolbox.GitToolBoxBundle;

public final class BlameTextFormatter {
    public static final String SEPARATOR = " \u2022 ";

    private BlameTextFormatter() {
    }

    public static String format(GitBlameLine line, BlameFormatOptions options, long nowMillis) {
        if (line == null || options == null) {
            return "";
        }
        String author = line.uncommitted() ? GitToolBoxBundle.message("blame.you") : safe(line.author());
        String date = options.relativeDate()
                ? DateText.relative(line.authorTimeMillis(), nowMillis)
                : DateText.absolute(line.authorTimeMillis(), options.datePattern());
        String message = line.uncommitted()
                ? GitToolBoxBundle.message("blame.uncommittedChanges")
                : safe(line.summary());
        message = truncate(message, options.maxMessageLength());

        StringBuilder head = new StringBuilder();
        if (options.showAuthor()) {
            head.append(author);
        }
        if (options.showDate()) {
            if (!head.isEmpty()) {
                head.append(", ");
            }
            head.append(date);
        }
        String body = options.showMessage() ? message : "";
        if (head.isEmpty()) {
            return body;
        }
        if (body.isEmpty()) {
            return head.toString();
        }
        return head + SEPARATOR + body;
    }

    static String truncate(String text, int maxLength) {
        if (maxLength <= 0 || text.length() <= maxLength) {
            return text;
        }
        if (maxLength == 1) {
            return "\u2026";
        }
        return text.substring(0, maxLength - 1) + "\u2026";
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
