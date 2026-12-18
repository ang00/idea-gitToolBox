package com.local.gittoolbox.ui;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.FileEditorManagerEvent;
import com.intellij.openapi.fileEditor.FileEditorManagerListener;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.util.Consumer;
import com.intellij.util.messages.MessageBusConnection;
import com.local.gittoolbox.GitActions;
import com.local.gittoolbox.GitToolBoxBundle;
import com.local.gittoolbox.GitToolBoxTopics;
import com.local.gittoolbox.core.DateText;
import com.local.gittoolbox.core.GitLastCommit;
import com.local.gittoolbox.core.GitStatusInfo;
import com.local.gittoolbox.core.GitStatusService;
import git4idea.GitBranch;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.List;

public final class GitToolBoxStatusWidget implements StatusBarWidget, StatusBarWidget.TextPresentation, Disposable {
    private final Project project;
    private final MessageBusConnection connection;
    private StatusBar statusBar;
    private String lastText = GitToolBoxBundle.message("status.text.git");

    public GitToolBoxStatusWidget(Project project) {
        this.project = project;
        this.connection = project.getMessageBus().connect(this);
        this.connection.subscribe(GitToolBoxTopics.STATE_CHANGED, this::refresh);
        this.connection.subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, new FileEditorManagerListener() {
            @Override
            public void selectionChanged(@NotNull FileEditorManagerEvent event) {
                Editor editor = event.getNewEditor() == null ? null
                        : FileEditorManager.getInstance(project).getSelectedTextEditor();
                if (editor != null) {
                    InlineBlameManager.getInstance(project).updateEditor(editor, false);
                }
                refresh();
            }
        });
    }

    @Override
    public @NotNull String ID() {
        return GitToolBoxStatusWidgetFactory.WIDGET_ID;
    }

    @Override
    public void install(@NotNull StatusBar statusBar) {
        this.statusBar = statusBar;
        refresh();
    }

    @Override
    public @NotNull String getText() {
        return lastText;
    }

    @Override
    public float getAlignment() {
        return 1.0f;
    }

    @Override
    public @NotNull String getTooltipText() {
        return buildTooltip();
    }

    @Override
    public @NotNull Consumer<MouseEvent> getClickConsumer() {
        return event -> GitToolBoxPopup.show(project, event.getComponent(), event);
    }

    @Override
    public @Nullable WidgetPresentation getPresentation() {
        return this;
    }

    void refresh() {
        if (project.isDisposed()) {
            return;
        }
        String newText = computeText();
        boolean changed = !newText.equals(lastText);
        lastText = newText;
        if (statusBar != null && statusBar.getWidget(ID()) == this) {
            statusBar.updateWidget(ID());
        } else if (changed && statusBar != null) {
            statusBar.updateWidget(ID());
        }
    }

    private GitRepository activeRepository(List<GitRepository> repositories) {
        GitRepositoryManager manager = GitRepositoryManager.getInstance(project);
        FileEditorManager editorManager = FileEditorManager.getInstance(project);
        VirtualFile[] files = editorManager.getSelectedFiles();
        if (files.length > 0) {
            GitRepository repo = manager.getRepositoryForFileQuick(files[0]);
            if (repo != null) {
                return repo;
            }
        }
        Editor editor = editorManager.getSelectedTextEditor();
        if (editor != null) {
            VirtualFile file = com.intellij.openapi.fileEditor.FileDocumentManager.getInstance().getFile(editor.getDocument());
            if (file != null) {
                GitRepository repo = manager.getRepositoryForFileQuick(file);
                if (repo != null) {
                    return repo;
                }
            }
        }
        return repositories.get(0);
    }

    private String branchOf(GitRepository repo, GitStatusInfo info) {
        if (info.branch() != null && !info.branch().isEmpty()) {
            return info.branch();
        }
        GitBranch branch = repo.getCurrentBranch();
        return branch == null ? "HEAD" : branch.getName();
    }

    private String computeText() {
        List<GitRepository> repositories = GitRepositoryManager.getInstance(project).getRepositories();
        if (repositories.isEmpty()) {
            return GitToolBoxBundle.message("status.text.git");
        }
        GitRepository repo = activeRepository(repositories);
        Path root = repo.getRoot().toNioPath();
        GitStatusInfo info = GitStatusService.getInstance(project).getStatus(root);
        StringBuilder builder = new StringBuilder(GitToolBoxBundle.message("status.text.prefix"))
                .append(branchOf(repo, info));
        if (info.detached()) {
            builder.append(" ").append(GitToolBoxBundle.message("branch.detached"));
        }
        if (info.ahead() > 0) {
            builder.append(" \u2191").append(info.ahead());
        }
        if (info.behind() > 0) {
            builder.append(" \u2193").append(info.behind());
        }
        if (info.changedFiles() > 0) {
            builder.append(" \u25CF");
        }
        String blame = currentBlameText();
        if (!blame.isEmpty()) {
            builder.append("  |  ").append(blame);
        }
        return builder.toString();
    }

    private String currentBlameText() {
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        if (editor == null) {
            return "";
        }
        return InlineBlameManager.getInstance(project).getCurrentBlameText(editor);
    }

    private String buildTooltip() {
        if (project.isDisposed()) {
            return GitToolBoxBundle.message("plugin.name");
        }
        List<GitRepository> repositories = GitRepositoryManager.getInstance(project).getRepositories();
        if (repositories.isEmpty()) {
            return GitToolBoxBundle.message("status.tooltip.noRepository");
        }
        GitRepository repo = activeRepository(repositories);
        Path root = repo.getRoot().toNioPath();
        GitStatusService service = GitStatusService.getInstance(project);
        GitStatusInfo info = service.getStatus(root);
        StringBuilder tooltip = new StringBuilder("<html><b>")
                .append(escape(GitToolBoxBundle.message("plugin.name"))).append("</b><br>");
        tooltip.append(escape(GitToolBoxBundle.message("tooltip.branch"))).append(escape(branchOf(repo, info)));
        if (info.detached()) {
            tooltip.append(" ").append(escape(GitToolBoxBundle.message("branch.detached")));
        }
        if (info.upstream() != null && !info.upstream().isEmpty()) {
            tooltip.append(" &rarr; ").append(escape(info.upstream()));
        }
        tooltip.append("<br>").append(escape(GitToolBoxBundle.message("tooltip.aheadBehind",
                info.ahead(), info.behind())));
        tooltip.append("<br>").append(escape(GitToolBoxBundle.message("tooltip.changedFiles", info.changedFiles())));
        GitLastCommit last = service.getLastCommit(root);
        if (last != null) {
            tooltip.append("<br>").append(escape(GitToolBoxBundle.message("tooltip.lastCommit")))
                    .append(escape(last.shortHash())).append(" ")
                    .append(escape(last.author())).append(", ")
                    .append(escape(DateText.relative(last.timeMillis(), System.currentTimeMillis())))
                    .append(" - ").append(escape(last.summary()));
        }
        String blame = currentBlameText();
        if (!blame.isEmpty()) {
            tooltip.append("<br>").append(escape(GitToolBoxBundle.message("tooltip.currentLine"))).append(escape(blame));
        }
        tooltip.append("</html>");
        return tooltip.toString();
    }

    static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    @Override
    public void dispose() {
        connection.disconnect();
        statusBar = null;
    }
}
