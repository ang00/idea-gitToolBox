package com.local.gittoolbox.core;

import com.intellij.openapi.project.Project;
import git4idea.config.GitExecutableManager;

public final class GitExecutables {
    private GitExecutables() {
    }

    public static String get(Project project) {
        try {
            if (project != null) {
                String path = GitExecutableManager.getInstance().getPathToGit(project);
                if (path != null && !path.isBlank()) {
                    return path;
                }
            }
        } catch (Throwable ignored) {
        }
        return GitExecutor.DEFAULT_EXECUTABLE;
    }
}
