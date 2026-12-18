package com.local.gittoolbox.settings;

import com.intellij.ide.projectView.ProjectView;
import com.intellij.openapi.project.Project;
import com.local.gittoolbox.core.GitBlameService;
import com.local.gittoolbox.core.GitStatusService;

final class GitStatusServiceRefresh {
    private GitStatusServiceRefresh() {
    }

    static void refreshProjectViewIfNeeded(Project project) {
        if (project == null || project.isDisposed()) {
            return;
        }
        GitBlameService.getInstance(project).invalidateAll();
        GitStatusService.getInstance(project).refreshAllAsync();
        try {
            ProjectView.getInstance(project).refresh();
        } catch (Throwable ignored) {
        }
    }
}
