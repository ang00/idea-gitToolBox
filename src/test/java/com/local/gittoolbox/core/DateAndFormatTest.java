package com.local.gittoolbox.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DateAndFormatTest {
    @Test
    public void relativeTimes() {
        long now = 1_700_000_000_000L;
        assertEquals("just now", DateText.relative(now - 10_000, now));
        assertEquals("1 minute ago", DateText.relative(now - 60_000, now));
        assertEquals("5 minutes ago", DateText.relative(now - 5 * 60_000, now));
        assertEquals("1 hour ago", DateText.relative(now - 3_600_000, now));
        assertEquals("2 hours ago", DateText.relative(now - 2 * 3_600_000L, now));
        assertEquals("3 days ago", DateText.relative(now - 3 * 86_400_000L, now));
        assertEquals("2 months ago", DateText.relative(now - 65 * 86_400_000L, now));
        assertEquals("1 year ago", DateText.relative(now - 400 * 86_400_000L, now));
        assertEquals("just now", DateText.relative(now + 60_000, now));
    }

    @Test
    public void absoluteTimeFallsBackOnInvalidPattern() {
        long time = 1_700_000_000_000L;
        String good = DateText.absolute(time, "yyyy");
        assertTrue(good.matches("\\d{4}"));
        String fallback = DateText.absolute(time, "not-a-[pattern");
        assertTrue(fallback.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}"));
    }

    @Test
    public void formatsBlameTextWithAllParts() {
        GitBlameLine line = new GitBlameLine("1234567890abcdef", "Alice", 1_700_000_000_000L, "fix the bug", "a.txt", false);
        BlameFormatOptions opts = new BlameFormatOptions(true, true, true, true, "yyyy-MM-dd", 100);
        long now = 1_700_000_000_000L + 5 * 60_000;
        assertEquals("Alice, 5 minutes ago \u2022 fix the bug", BlameTextFormatter.format(line, opts, now));
    }

    @Test
    public void formatsBlameTextHonouringTogglesAndTruncation() {
        GitBlameLine line = new GitBlameLine("123", "Alice", 1_700_000_000_000L, "a very long commit message", "a.txt", false);
        long now = 1_700_000_000_000L;

        assertEquals("a very long commit message",
                BlameTextFormatter.format(line, new BlameFormatOptions(false, false, true, true, "yyyy", 100), now));
        assertEquals("Alice",
                BlameTextFormatter.format(line, new BlameFormatOptions(true, false, false, true, "yyyy", 100), now));
        assertEquals("", BlameTextFormatter.format(line,
                new BlameFormatOptions(false, false, false, true, "yyyy", 100), now));
        assertEquals("Alice \u2022 a very\u2026",
                BlameTextFormatter.format(line, new BlameFormatOptions(true, false, true, false, "yyyy", 7), now));
    }

    @Test
    public void formatsUncommittedLines() {
        GitBlameLine line = new GitBlameLine("0000000000000000000000000000000000000000", "Not Committed Yet",
                1_700_000_000_000L, "Version of a.txt from a.txt", "a.txt", true);
        BlameFormatOptions opts = new BlameFormatOptions(true, true, true, true, "yyyy", 100);
        assertEquals("You, just now \u2022 Uncommitted changes",
                BlameTextFormatter.format(line, opts, 1_700_000_000_000L));
    }
}
