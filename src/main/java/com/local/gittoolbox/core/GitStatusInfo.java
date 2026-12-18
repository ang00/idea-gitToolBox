package com.local.gittoolbox.core;

/**
 * Branch and working tree summary for one repository.
 */
public record GitStatusInfo(
        String branch,
        String upstream,
        int ahead,
        int behind,
        int changedFiles,
        boolean detached
) {
    public static final GitStatusInfo EMPTY = new GitStatusInfo("", "", 0, 0, 0, false);
}
