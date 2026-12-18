package com.local.gittoolbox;

import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.options.ShowSettingsUtil;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.local.gittoolbox.core.BlameSourceLoader;
import com.local.gittoolbox.core.GitBlameLine;
import com.local.gittoolbox.core.GitBlameService;
import com.local.gittoolbox.core.GitExecutables;
import com.local.gittoolbox.core.GitExecutor;
import com.local.gittoolbox.core.GitLogLoader;
import com.local.gittoolbox.core.GitRepoLocator;
import com.local.gittoolbox.core.GitStatusService;
import com.local.gittoolbox.ui.BlameDialog;
import com.local.gittoolbox.ui.GitLogDialog;
import com.local.gittoolbox.ui.InlineBlameManager;
import com.local.gittoolbox.ui.StatusBarUpdater;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;

/**
 * Shared implementations behind menu actions and the status bar widget popup.
 */
public final class GitActions {
    private static final String NOTIFICATION_GROUP = "LocalGitToolBox.Notifications";

    private GitActions() {
    }

    public static void notifyUser(Project project, String title, String content, NotificationType type) {
        try {
            NotificationGroupManager.getInstance()
                    .getNotificationGroup(NOTIFICATION_GROUP)
                    .createNotification(title, content == null ? "" : content, type)
                    .notify(project);
        } catch (Throwable ignored) {
        }
    }

    public static @Nullable GitRepository activeRepository(Project project) {
        GitRepositoryManager manager = GitRepositoryManager.getInstance(project);
        List<GitRepository> repositories = manager.getRepositories();
        if (repositories.isEmpty()) {
            return null;
        }
        FileEditorManager fileEditorManager = FileEditorManager.getInstance(project);
        VirtualFile[] selectedFiles = fileEditorManager.getSelectedFiles();
        if (selectedFiles.length > 0) {
            GitRepository repo = manager.getRepositoryForFileQuick(selectedFiles[0]);
            if (repo != null) {
                return repo;
            }
        }
        Editor editor = fileEditorManager.getSelectedTextEditor();
        if (editor != null) {
            VirtualFile file = FileDocumentManager.getInstance().getFile(editor.getDocument());
            if (file != null) {
                GitRepository repo = manager.getRepositoryForFileQuick(file);
                if (repo != null) {
                    return repo;
                }
            }
        }
        return repositories.get(0);
    }

    public static void fetchAll(Project project) {
        if (project == null) {
            return;
        }
        List<GitRepository> repositories = GitRepositoryManager.getInstance(project).getRepositories();
        if (repositories.isEmpty()) {
            notifyUser(project, GitToolBoxBundle.message("action.notification.title"),
                    GitToolBoxBundle.message("message.noRepository"), NotificationType.INFORMATION);
            return;
        }
        new Task.Backgroundable(project, GitToolBoxBundle.message("progress.fetchAll"), true) {
            private String summary = "";
            private boolean allOk = true;

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                StringBuilder builder = new StringBuilder();
                String executable = GitExecutables.get(project);
                for (GitRepository repository : repositories) {
                    indicator.checkCanceled();
                    Path root = repository.getRoot().toNioPath();
                    indicator.setText2(root.toString());
                    GitExecutor.Result result = GitExecutor.run(root, executable, 120, "fetch", "--all", "--prune");
                    if (!result.isSuccess()) {
                        allOk = false;
                    }
                    builder.append(root.getFileName() == null ? root.toString() : root.getFileName().toString())
                            .append(": ")
                            .append(result.isSuccess()
                                    ? GitToolBoxBundle.message("fetch.status.ok")
                                    : result.errorMessage())
                            .append("\n");
                }
                summary = builder.toString().trim();
            }

            @Override
            public void onSuccess() {
                refresh(project);
                notifyUser(project, GitToolBoxBundle.message("notification.fetchFinished.title"), summary,
                        allOk ? NotificationType.INFORMATION : NotificationType.WARNING);
            }
        }.queue();
    }

    public static void pull(Project project) {
        runRepoCommand(project, GitToolBoxBundle.message("command.pull"), "pull");
    }

    public static void push(Project project) {
        runRepoCommand(project, GitToolBoxBundle.message("command.push"), "push");
    }

    private static void runRepoCommand(Project project, String title, String command) {
        if (project == null) {
            return;
        }
        GitRepository repository = activeRepository(project);
        if (repository == null) {
            notifyUser(project, GitToolBoxBundle.message("action.notification.title"),
                    GitToolBoxBundle.message("message.noRepository"), NotificationType.INFORMATION);
            return;
        }
        Path root = repository.getRoot().toNioPath();
        new Task.Backgroundable(project, GitToolBoxBundle.message("progress.repoCommand", title), true) {
            private GitExecutor.Result result;
            private String executable;

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                indicator.setText2(root.toString());
                executable = GitExecutables.get(project);
                result = GitExecutor.run(root, executable, 180, command);
            }

            @Override
            public void onSuccess() {
                refresh(project);
                if (result == null) {
                    return;
                }
                String output = result.isSuccess()
                        ? (result.stdout().isBlank()
                                ? GitToolBoxBundle.message("message.commandCompleted", title)
                                : result.stdout().trim())
                        : result.errorMessage();
                if (output.length() > 1500) {
                    output = output.substring(0, 1500) + "\u2026";
                }
                String notificationTitle = result.isSuccess()
                        ? GitToolBoxBundle.message("notification.command.finished", title)
                        : GitToolBoxBundle.message("notification.command.failed", title);
                notifyUser(project, notificationTitle, output,
                        result.isSuccess() ? NotificationType.INFORMATION : NotificationType.WARNING);
            }
        }.queue();
    }

    private static void refresh(Project project) {
        if (project == null || project.isDisposed()) {
            return;
        }
        GitBlameService.getInstance(project).invalidateAll();
        GitStatusService.getInstance(project).refreshAllAsync();
        InlineBlameManager.getInstance(project).refreshAllEditors(true);
        StatusBarUpdater.update(project);
    }

    public static void showBlame(Project project) {
        if (project == null) {
            return;
        }
        Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
        String blameTitle = GitToolBoxBundle.message("dialog.blame.title");
        if (editor == null) {
            Messages.showInfoMessage(project, GitToolBoxBundle.message("message.openFileFirst"), blameTitle);
            return;
        }
        VirtualFile virtualFile = FileDocumentManager.getInstance().getFile(editor.getDocument());
        if (virtualFile == null || virtualFile.isDirectory() || !virtualFile.isInLocalFileSystem()) {
            Messages.showInfoMessage(project, GitToolBoxBundle.message("message.notLocalFile"), blameTitle);
            return;
        }
        Path file = virtualFile.toNioPath();
        Path repoRoot = GitRepoLocator.findRepoRoot(file);
        if (repoRoot == null) {
            Messages.showInfoMessage(project, GitToolBoxBundle.message("message.notInRepo"), blameTitle);
            return;
        }
        new Task.Backgroundable(project, GitToolBoxBundle.message("progress.loadBlame"), false) {
            private GitBlameService.CachedBlame blame;
            private List<String> sourceLines = List.of();

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                indicator.setText2(file.toString());
                blame = GitBlameService.getInstance(project).load(repoRoot, file, true);
                if (blame != null && blame.success()) {
                    sourceLines = BlameSourceLoader.load(file);
                }
            }

            @Override
            public void onSuccess() {
                if (project.isDisposed()) {
                    return;
                }
                if (blame == null || !blame.success()) {
                    String error = blame == null || blame.error().isBlank()
                            ? GitToolBoxBundle.message("message.blameFailedUnknown")
                            : GitToolBoxBundle.message("message.blameFailed", blame.error());
                    Messages.showErrorDialog(project, error, blameTitle);
                    return;
                }
                List<GitBlameLine> lines = blame.lines();
                if (lines.isEmpty()) {
                    Messages.showInfoMessage(project, GitToolBoxBundle.message("message.noBlameInfo"), blameTitle);
                    return;
                }
                new BlameDialog(project, file, lines, sourceLines).show();
            }
        }.queue();
    }

    public static void showLog(Project project) {
        if (project == null) {
            return;
        }
        String logTitle = GitToolBoxBundle.message("dialog.log.title");
        GitRepository repository = activeRepository(project);
        if (repository == null) {
            Messages.showInfoMessage(project, GitToolBoxBundle.message("message.noRepository"), logTitle);
            return;
        }
        Path root = repository.getRoot().toNioPath();
        new Task.Backgroundable(project, GitToolBoxBundle.message("progress.loadLog"), false) {
            private GitLogLoader.LogResult log;

            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                indicator.setText2(root.toString());
                log = GitLogLoader.load(root, GitExecutables.get(project), 200);
            }

            @Override
            public void onSuccess() {
                if (project.isDisposed()) {
                    return;
                }
                if (log == null || !log.success()) {
                    Messages.showInfoMessage(project,
                            GitToolBoxBundle.message("message.logFailed", log == null ? "unknown error" : log.error()),
                            logTitle);
                    return;
                }
                if (log.output().isBlank()) {
                    Messages.showInfoMessage(project, GitToolBoxBundle.message("message.noCommits"), logTitle);
                    return;
                }
                new GitLogDialog(project, log.output()).show();
            }
        }.queue();
    }

    public static void openSettings(Project project) {
        if (project == null) {
            return;
        }
        ShowSettingsUtil.getInstance().showSettingsDialog(project, "LocalGitToolBox.Settings");
    }

    public static void toggleInlineBlame(Project project) {
        if (project == null) {
            return;
        }
        com.local.gittoolbox.settings.GitToolBoxSettings settings =
                com.local.gittoolbox.settings.GitToolBoxSettings.getInstance(project);
        boolean newValue = !settings.getState().inlineBlameEnabled;
        settings.getState().inlineBlameEnabled = newValue;
        InlineBlameManager.getInstance(project).refreshAll();
        StatusBarUpdater.update(project);
    }
}
