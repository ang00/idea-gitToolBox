package com.local.gittoolbox.core;

import java.nio.file.Path;
import java.util.Map;

public final class GitStatusMapLoader {
    private GitStatusMapLoader() {
    }

    public static Map<String, GitFileStatus> load(Path repoRoot, String executable, long timeoutSeconds) {
        GitExecutor.Result result = GitExecutor.run(
                repoRoot,
                executable,
                timeoutSeconds,
                "-c", "core.quotepath=false",
                "status", "--porcelain=v2", "-z", "--untracked-files=all");
        if (!result.isSuccess()) {
            return Map.of();
        }
        return GitStatusMapParser.parse(result.stdout());
    }
}
