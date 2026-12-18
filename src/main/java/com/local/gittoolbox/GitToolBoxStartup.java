package com.local.gittoolbox;

import com.intellij.openapi.project.Project;
import com.local.gittoolbox.core.AutoFetchService;
import com.local.gittoolbox.core.GitStatusService;
import com.local.gittoolbox.settings.GitToolBoxSettings;
import com.local.gittoolbox.ui.InlineBlameManager;

public final class GitToolBoxStartup {
    private GitToolBoxStartup() {
    }

    public static void init(Project project) {
        if (project == null || project.isDisposed()) {
            return;
        }
        GitToolBoxSettings.getInstance(project);
        GitStatusService.getInstance(project).warmup();
        InlineBlameManager.getInstance(project).initialize();
        AutoFetchService.getInstance(project).settingsChanged();
    }
}
