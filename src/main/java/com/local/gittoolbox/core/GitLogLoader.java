package com.local.gittoolbox.core;

import java.nio.file.Path;

public final class GitLogLoader {
    private GitLogLoader() {
    }

    public record LogResult(boolean success, String output, String error) {
    }

    public static LogResult load(Path repoRoot, String executable, int maxCount) {
        GitExecutor.Result result = GitExecutor.run(
                repoRoot,
                executable,
                20,
                "-c", "core.quotepath=false",
                "log", "--graph", "--decorate", "--oneline", "--all", "-n", String.valueOf(Math.max(1, maxCount)));
        if (!result.isSuccess()) {
            return new LogResult(false, "", result.errorMessage());
        }
        return new LogResult(true, result.stdout(), "");
    }
}
