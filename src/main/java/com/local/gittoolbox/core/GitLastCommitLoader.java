package com.local.gittoolbox.core;

import java.nio.file.Path;

public final class GitLastCommitLoader {
    private GitLastCommitLoader() {
    }

    public static GitLastCommit load(Path repoRoot, String executable, long timeoutSeconds) {
        GitExecutor.Result result = GitExecutor.run(
                repoRoot,
                executable,
                timeoutSeconds,
                "-c", "core.quotepath=false",
                "log", "-1", "--format=%h%x00%an%x00%at%x00%s");
        if (!result.isSuccess()) {
            return null;
        }
        String out = result.stdout();
        while (out.endsWith("\n") || out.endsWith("\r")) {
            out = out.substring(0, out.length() - 1);
        }
        if (out.isEmpty()) {
            return null;
        }
        String[] parts = out.split("\0", 4);
        if (parts.length < 4) {
            return null;
        }
        long timeMillis = 0;
        try {
            timeMillis = Long.parseLong(parts[2].trim()) * 1000L;
        } catch (NumberFormatException ignored) {
        }
        return new GitLastCommit(parts[0], parts[1], timeMillis, parts[3]);
    }
}
