package com.local.gittoolbox.core;

/**
 * Blame information for a single line of a file.
 */
public record GitBlameLine(
        String commitHash,
        String author,
        long authorTimeMillis,
        String summary,
        String filename,
        boolean uncommitted
) {
    public String shortHash() {
        return commitHash == null ? "" : commitHash.substring(0, Math.min(8, commitHash.length()));
    }
}
