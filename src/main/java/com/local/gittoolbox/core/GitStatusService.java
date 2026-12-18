package com.local.gittoolbox.core;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.util.Alarm;
import com.intellij.util.messages.MessageBusConnection;
import com.local.gittoolbox.GitToolBoxTopics;
import com.local.gittoolbox.settings.GitToolBoxSettings;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryChangeListener;
import git4idea.repo.GitRepositoryManager;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Keeps an in-memory snapshot of branch/status/last-commit/status-map information for every
 * repository of the project, refreshed asynchronously on git events.
 */
public final class GitStatusService implements Disposable {
    public static final class RepoState {
        volatile GitStatusInfo status = GitStatusInfo.EMPTY;
        volatile Map<String, GitFileStatus> files = Map.of();
        volatile GitLastCommit lastCommit;
        volatile boolean loaded;
        final AtomicBoolean refreshing = new AtomicBoolean(false);
        final AtomicBoolean refreshPending = new AtomicBoolean(false);
    }

    private final Project project;
    private final Map<Path, RepoState> states = new ConcurrentHashMap<>();
    private final Alarm refreshAlarm;
    private final MessageBusConnection connection;
    private volatile boolean warmupDone;

    public GitStatusService(Project project) {
        this.project = project;
        this.refreshAlarm = new Alarm(Alarm.ThreadToUse.POOLED_THREAD, this);
        this.connection = project.getMessageBus().connect(this);
        this.connection.subscribe(GitRepository.GIT_REPO_CHANGE, (GitRepositoryChangeListener) repository -> {
            GitBlameService.getInstance(project).invalidateAll();
            scheduleRefresh(150);
        });
        ApplicationManager.getApplication().getMessageBus().connect(this).subscribe(
                VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
                    @Override
                    public void after(@NotNull List<? extends VFileEvent> events) {
                        boolean relevant = false;
                        for (VFileEvent event : events) {
                            String path = event.getPath();
                            if (path != null && (path.contains("/.git/") || path.endsWith("/.git"))) {
                                relevant = true;
                                break;
                            }
                        }
                        if (relevant) {
                            scheduleRefresh(400);
                        }
                    }
                });
    }

    public static GitStatusService getInstance(Project project) {
        return project.getService(GitStatusService.class);
    }

    public void warmup() {
        if (warmupDone) {
            return;
        }
        warmupDone = true;
        refreshAllAsync();
    }

    private void scheduleRefresh(long delayMs) {
        if (project.isDisposed()) {
            return;
        }
        refreshAlarm.cancelAllRequests();
        refreshAlarm.addRequest(this::refreshAllAsync, delayMs);
    }

    private static Path normalize(Path root) {
        return root.toAbsolutePath().normalize();
    }

    public void refreshAllAsync() {
        if (project.isDisposed()) {
            return;
        }
        List<GitRepository> repositories = GitRepositoryManager.getInstance(project).getRepositories();
        for (GitRepository repository : repositories) {
            refreshRepoAsync(repository.getRoot().toNioPath());
        }
    }

    public void refreshRepoAsync(Path repoRoot) {
        if (project.isDisposed() || repoRoot == null) {
            return;
        }
        Path root = normalize(repoRoot);
        RepoState state = states.computeIfAbsent(root, k -> new RepoState());
        if (!state.refreshing.compareAndSet(false, true)) {
            state.refreshPending.set(true);
            return;
        }
        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            try {
                String executable = GitExecutables.get(project);
                GitStatusInfo info = GitStatusLoader.load(root, executable, 15);
                Map<String, GitFileStatus> files = GitStatusMapLoader.load(root, executable, 15);
                GitLastCommit lastCommit = GitLastCommitLoader.load(root, executable, 10);
                state.status = info;
                state.files = files;
                state.lastCommit = lastCommit;
                state.loaded = true;
            } catch (Throwable ignored) {
            } finally {
                state.refreshing.set(false);
                if (state.refreshPending.getAndSet(false) && !project.isDisposed()) {
                    refreshRepoAsync(root);
                }
            }
            ApplicationManager.getApplication().invokeLater(() -> {
                if (project.isDisposed()) {
                    return;
                }
                publishState();
                GitToolBoxSettings settings = GitToolBoxSettings.getInstance(project);
                if (settings != null && (settings.getState().projectViewColorsEnabled
                        || settings.getState().projectViewBranchEnabled)) {
                    refreshProjectView();
                }
            });
        });
    }

    private void refreshProjectView() {
        try {
            com.intellij.ide.projectView.ProjectView.getInstance(project).refresh();
        } catch (Throwable ignored) {
        }
    }

    public void publishState() {
        if (!project.isDisposed()) {
            project.getMessageBus().syncPublisher(GitToolBoxTopics.STATE_CHANGED).stateChanged();
        }
    }

    public GitStatusInfo getStatus(Path repoRoot) {
        RepoState state = states.get(normalize(repoRoot));
        return state == null ? GitStatusInfo.EMPTY : state.status;
    }

    public GitLastCommit getLastCommit(Path repoRoot) {
        RepoState state = states.get(normalize(repoRoot));
        return state == null ? null : state.lastCommit;
    }

    public boolean isLoaded(Path repoRoot) {
        RepoState state = states.get(normalize(repoRoot));
        return state != null && state.loaded;
    }

    public GitFileStatus getFileStatus(Path repoRoot, String relativePath) {
        RepoState state = states.get(normalize(repoRoot));
        if (state == null) {
            return null;
        }
        return state.files.get(relativePath);
    }

    public void invalidateAll() {
        for (RepoState state : states.values()) {
            state.loaded = false;
        }
    }

    @Override
    public void dispose() {
        refreshAlarm.cancelAllRequests();
        connection.disconnect();
    }
}
