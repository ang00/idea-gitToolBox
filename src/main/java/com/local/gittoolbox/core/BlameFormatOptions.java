package com.local.gittoolbox.core;

public record BlameFormatOptions(
        boolean showAuthor,
        boolean showDate,
        boolean showMessage,
        boolean relativeDate,
        String datePattern,
        int maxMessageLength
) {
}
