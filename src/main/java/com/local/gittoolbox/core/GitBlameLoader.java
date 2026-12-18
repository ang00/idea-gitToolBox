package com.local.gittoolbox.core;

import java.nio.file.Path;
import java.util.List;

public final class GitBlameLoader {
    private GitBlameLoader() {
    }

    public record BlameResult(boolean success, List<GitBlameLine> lines, String error) {
    }

    public static BlameResult load(Path repoRoot, Path file, String executable, long timeoutSeconds) {
        String relative = repoRoot.relativize(file).toString().replace('\\', '/');
        GitExecutor.Result result = GitExecutor.run(
                repoRoot,
                executable,
                timeoutSeconds,
                "-c", "core.quotepath=false",
                "blame", "--line-porcelain", "--", relative);
        if (!result.isSuccess()) {
            return new BlameResult(false, List.of(), result.errorMessage());
        }
        return new BlameResult(true, BlameParser.parse(result.stdout()), "");
    }
}
