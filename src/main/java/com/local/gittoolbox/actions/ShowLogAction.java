package com.local.gittoolbox.actions;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import com.local.gittoolbox.GitActions;
import org.jetbrains.annotations.NotNull;

public final class ShowLogAction extends AnAction {
    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        GitActions.showLog(event.getProject());
    }

    @Override
    public void update(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        event.getPresentation().setEnabledAndVisible(project != null);
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }
}
