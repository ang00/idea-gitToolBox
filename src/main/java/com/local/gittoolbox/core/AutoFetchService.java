package com.local.gittoolbox.core;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.util.Alarm;
import com.local.gittoolbox.settings.GitToolBoxSettings;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryManager;

/**
 * Optional background auto-fetch scheduled with an IDE alarm. Runs only when enabled in settings.
 */
public final class AutoFetchService implements Disposable {
    private final Project project;
    private final Alarm alarm;

    public AutoFetchService(Project project) {
        this.project = project;
        this.alarm = new Alarm(Alarm.ThreadToUse.POOLED_THREAD, this);
    }

    public static AutoFetchService getInstance(Project project) {
        return project.getService(AutoFetchService.class);
    }

    public synchronized void settingsChanged() {
        alarm.cancelAllRequests();
        if (project.isDisposed()) {
            return;
        }
        GitToolBoxSettings.State state = GitToolBoxSettings.getInstance(project).getState();
        if (state.autoFetchEnabled && state.autoFetchIntervalMinutes > 0) {
            scheduleNext(Math.max(1, state.autoFetchIntervalMinutes) * 60_000L);
        }
    }

    private void scheduleNext(long delayMs) {
        if (project.isDisposed()) {
            return;
        }
        alarm.addRequest(() -> {
            if (project.isDisposed()) {
                return;
            }
            GitToolBoxSettings.State state = GitToolBoxSettings.getInstance(project).getState();
            if (!state.autoFetchEnabled) {
                return;
            }
            fetchAll();
            if (!project.isDisposed()) {
                scheduleNext(Math.max(1, state.autoFetchIntervalMinutes) * 60_000L);
            }
        }, delayMs);
    }

    private void fetchAll() {
        if (project.isDisposed()) {
            return;
        }
        String executable = GitExecutables.get(project);
        for (GitRepository repository : GitRepositoryManager.getInstance(project).getRepositories()) {
            if (project.isDisposed()) {
                return;
            }
            GitExecutor.run(repository.getRoot().toNioPath(), executable, 90, "fetch", "--all", "--prune");
        }
        ApplicationManager.getApplication().invokeLater(() -> {
            if (!project.isDisposed()) {
                GitStatusService.getInstance(project).refreshAllAsync();
            }
        });
    }

    @Override
    public void dispose() {
        alarm.cancelAllRequests();
    }
}
