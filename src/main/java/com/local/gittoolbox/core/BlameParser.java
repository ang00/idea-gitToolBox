package com.local.gittoolbox.core;

import com.local.gittoolbox.GitToolBoxBundle;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the output of {@code git blame --line-porcelain}.
 */
public final class BlameParser {
    private static final Pattern HEADER = Pattern.compile("^([0-9a-fA-F]{40,64}) (\\d+) (\\d+)(?: (\\d+))?$");

    private BlameParser() {
    }

    private static final class CommitInfo {
        final String hash;
        String author = GitToolBoxBundle.message("blame.unknownAuthor");
        long authorTimeMillis;
        String summary = "";
        String filename = "";
        boolean uncommitted;

        CommitInfo(String hash) {
            this.hash = hash;
            boolean allZero = !hash.isEmpty();
            for (int i = 0; i < hash.length(); i++) {
                if (hash.charAt(i) != '0') {
                    allZero = false;
                    break;
                }
            }
            this.uncommitted = allZero;
        }
    }

    public static List<GitBlameLine> parse(String porcelainOutput) {
        List<GitBlameLine> entries = new ArrayList<>();
        if (porcelainOutput == null || porcelainOutput.isEmpty()) {
            return entries;
        }
        String[] lines = porcelainOutput.split("\n", -1);
        CommitInfo current = null;
        for (String line : lines) {
            if (line.startsWith("\t")) {
                if (current != null) {
                    entries.add(new GitBlameLine(
                            current.hash,
                            current.author,
                            current.authorTimeMillis,
                            current.summary,
                            current.filename,
                            current.uncommitted));
                }
                current = null;
                continue;
            }
            if (line.isEmpty()) {
                continue;
            }
            Matcher matcher = HEADER.matcher(line);
            if (matcher.matches()) {
                current = new CommitInfo(matcher.group(1));
                continue;
            }
            if (current == null) {
                continue;
            }
            int space = line.indexOf(' ');
            String key = space < 0 ? line : line.substring(0, space);
            String value = space < 0 ? "" : line.substring(space + 1);
            switch (key) {
                case "author" -> current.author = value;
                case "author-time" -> {
                    try {
                        current.authorTimeMillis = Long.parseLong(value.trim()) * 1000L;
                    } catch (NumberFormatException ignored) {
                    }
                }
                case "summary" -> current.summary = value;
                case "filename" -> current.filename = value;
                default -> {
                }
            }
        }
        return entries;
    }
}
