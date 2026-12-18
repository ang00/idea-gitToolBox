package com.local.gittoolbox.core;

import java.nio.file.Path;

public final class GitStatusLoader {
    private GitStatusLoader() {
    }

    public static GitStatusInfo load(Path repoRoot, String executable, long timeoutSeconds) {
        GitExecutor.Result result = GitExecutor.run(
                repoRoot,
                executable,
                timeoutSeconds,
                "-c", "core.quotepath=false",
                "status", "--porcelain=v2", "--branch");
        return GitStatusParser.parseOrEmpty(result);
    }
}
