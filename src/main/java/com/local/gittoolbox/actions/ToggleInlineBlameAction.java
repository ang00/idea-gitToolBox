package com.local.gittoolbox.actions;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.ToggleAction;
import com.intellij.openapi.project.Project;
import com.local.gittoolbox.settings.GitToolBoxSettings;
import com.local.gittoolbox.ui.InlineBlameManager;
import com.local.gittoolbox.ui.StatusBarUpdater;
import org.jetbrains.annotations.NotNull;

public final class ToggleInlineBlameAction extends ToggleAction {
    @Override
    public boolean isSelected(@NotNull AnActionEvent event) {
        Project project = event.getProject();
        return project != null && GitToolBoxSettings.getInstance(project).getState().inlineBlameEnabled;
    }

    @Override
    public void setSelected(@NotNull AnActionEvent event, boolean state) {
        Project project = event.getProject();
        if (project == null) {
            return;
        }
        GitToolBoxSettings.getInstance(project).getState().inlineBlameEnabled = state;
        InlineBlameManager.getInstance(project).refreshAll();
        StatusBarUpdater.update(project);
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.EDT;
    }
}
