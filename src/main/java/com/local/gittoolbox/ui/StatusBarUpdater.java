package com.local.gittoolbox.ui;

import com.intellij.openapi.project.Project;

public final class StatusBarUpdater {
    private StatusBarUpdater() {
    }

    public static void update(Project project) {
        GitStatusServiceEvents.publish(project);
    }
}
