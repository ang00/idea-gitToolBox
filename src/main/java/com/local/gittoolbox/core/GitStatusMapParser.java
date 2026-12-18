package com.local.gittoolbox.core;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parses {@code git status --porcelain=v2 -z --untracked-files=all} into a map of
 * repository-relative path to status.
 */
public final class GitStatusMapParser {
    private GitStatusMapParser() {
    }

    public static Map<String, GitFileStatus> parse(String output) {
        Map<String, GitFileStatus> result = new LinkedHashMap<>();
        if (output == null || output.isEmpty()) {
            return result;
        }
        java.util.List<String> tokens = new java.util.ArrayList<>();
        int start = 0;
        for (int i = 0; i < output.length(); i++) {
            if (output.charAt(i) == '\0') {
                tokens.add(output.substring(start, i));
                start = i + 1;
            }
        }
        if (start < output.length()) {
            tokens.add(output.substring(start));
        }
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if (token.isEmpty()) {
                continue;
            }
            char type = token.charAt(0);
            if (type == '1') {
                String[] parts = token.split(" ", 9);
                if (parts.length >= 9) {
                    result.put(parts[8], mapXY(parts[1], false));
                }
            } else if (type == '2') {
                String[] parts = token.split(" ", 10);
                if (parts.length >= 10) {
                    result.put(parts[9], mapXY(parts[1], true));
                    if (i + 1 < tokens.size()) {
                        String original = tokens.get(++i);
                        if (!original.isEmpty()) {
                            result.putIfAbsent(original, GitFileStatus.DELETED);
                        }
                    }
                }
            } else if (type == 'u') {
                String[] parts = token.split(" ", 11);
                if (parts.length >= 11) {
                    result.put(parts[10], GitFileStatus.CONFLICT);
                }
            } else if (type == '?') {
                if (token.length() > 2) {
                    result.put(token.substring(2), GitFileStatus.UNTRACKED);
                }
            }
        }
        return result;
    }

    private static GitFileStatus mapXY(String xy, boolean rename) {
        if (xy.length() < 2) {
            return GitFileStatus.MODIFIED;
        }
        char x = xy.charAt(0);
        char y = xy.charAt(1);
        if (x == 'U' || y == 'U' || ("AA".equals(xy)) || ("DD".equals(xy))) {
            return GitFileStatus.CONFLICT;
        }
        if (y == 'D' || (x == 'D' && y == '.')) {
            return GitFileStatus.DELETED;
        }
        if (x == 'A') {
            return GitFileStatus.ADDED;
        }
        if (x == 'R' || rename) {
            return GitFileStatus.RENAMED;
        }
        return GitFileStatus.MODIFIED;
    }
}
