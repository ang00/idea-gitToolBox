package com.local.gittoolbox.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.openapi.wm.StatusBarWidgetFactory;
import com.local.gittoolbox.GitToolBoxBundle;
import com.local.gittoolbox.GitToolBoxStartup;
import org.jetbrains.annotations.NotNull;

public final class GitToolBoxStatusWidgetFactory implements StatusBarWidgetFactory {
    public static final String WIDGET_ID = "LocalGitToolBox.StatusWidget";

    @Override
    public @NotNull String getId() {
        return WIDGET_ID;
    }

    @Override
    public @NotNull String getDisplayName() {
        return GitToolBoxBundle.message("plugin.name");
    }

    @Override
    public boolean isAvailable(@NotNull Project project) {
        return !project.isDisposed();
    }

    @Override
    public @NotNull StatusBarWidget createWidget(@NotNull Project project) {
        GitToolBoxStartup.init(project);
        return new GitToolBoxStatusWidget(project);
    }

    @Override
    public void disposeWidget(@NotNull StatusBarWidget widget) {
        widget.dispose();
    }

    @Override
    public boolean canBeEnabledOn(@NotNull StatusBar statusBar) {
        return true;
    }

    @Override
    public boolean isEnabledByDefault() {
        return true;
    }
}
