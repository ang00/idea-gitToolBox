package com.local.gittoolbox.ui;

import com.intellij.openapi.project.Project;
import com.local.gittoolbox.GitToolBoxTopics;

final class GitStatusServiceEvents {
    private GitStatusServiceEvents() {
    }

    static void publish(Project project) {
        if (project != null && !project.isDisposed()) {
            project.getMessageBus().syncPublisher(GitToolBoxTopics.STATE_CHANGED).stateChanged();
        }
    }
}
