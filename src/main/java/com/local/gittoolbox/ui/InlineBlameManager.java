package com.local.gittoolbox.ui;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Caret;
import com.intellij.openapi.editor.CaretModel;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.Inlay;
import com.intellij.openapi.editor.event.CaretEvent;
import com.intellij.openapi.editor.event.CaretListener;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.editor.event.EditorFactoryEvent;
import com.intellij.openapi.editor.event.EditorFactoryListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.util.Alarm;
import com.local.gittoolbox.GitToolBoxTopics;
import com.local.gittoolbox.core.BlameTextFormatter;
import com.local.gittoolbox.core.GitBlameLine;
import com.local.gittoolbox.core.GitBlameService;
import com.local.gittoolbox.core.GitRepoLocator;
import com.local.gittoolbox.settings.GitToolBoxSettings;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryChangeListener;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Attaches to every editor of the project and renders blame for the caret line.
 */
public final class InlineBlameManager implements Disposable {
    private static final class EditorState {
        final CaretListener caretListener;
        final DocumentListener documentListener;
        Inlay inlay;
        String text = "";
        Path filePath;
        long seq;

        EditorState(CaretListener caretListener, DocumentListener documentListener) {
            this.caretListener = caretListener;
            this.documentListener = documentListener;
        }
    }

    private final Project project;
    private final Map<Editor, EditorState> editors = new ConcurrentHashMap<>();
    private final Alarm alarm;
    private boolean initialized;

    public InlineBlameManager(Project project) {
        this.project = project;
        this.alarm = new Alarm(Alarm.ThreadToUse.SWING_THREAD, this);
    }

    public static InlineBlameManager getInstance(Project project) {
        return project.getService(InlineBlameManager.class);
    }

    public void initialize() {
        if (initialized || project.isDisposed()) {
            return;
        }
        initialized = true;
        EditorFactory.getInstance().addEditorFactoryListener(new EditorFactoryListener() {
            @Override
            public void editorCreated(@NotNull EditorFactoryEvent event) {
                attach(event.getEditor());
            }

            @Override
            public void editorReleased(@NotNull EditorFactoryEvent event) {
                detach(event.getEditor());
            }
        }, this);
        for (Editor editor : EditorFactory.getInstance().getAllEditors()) {
            attach(editor);
        }
        ApplicationManager.getApplication().getMessageBus().connect(this).subscribe(
                VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
                    @Override
                    public void after(@NotNull List<? extends VFileEvent> events) {
                        handleVfsEvents(events);
                    }
                });
        project.getMessageBus().connect(this).subscribe(
                GitRepository.GIT_REPO_CHANGE, (GitRepositoryChangeListener) repository -> {
                    GitBlameService.getInstance(project).invalidateAll();
                    scheduleRefreshAll(200, false);
                });
    }

    private void handleVfsEvents(List<? extends VFileEvent> events) {
        if (project.isDisposed()) {
            return;
        }
        boolean gitChanged = false;
        boolean filesChanged = false;
        for (VFileEvent event : events) {
            String rawPath = event.getPath();
            if (rawPath == null) {
                continue;
            }
            String path = rawPath.replace('\\', '/');
            if (path.contains("/.git/") || path.endsWith("/.git")) {
                gitChanged = true;
                continue;
            }
            for (EditorState state : editors.values()) {
                Path filePath = state.filePath;
                if (filePath != null && sameFile(path, filePath)) {
                    GitBlameService.getInstance(project).invalidate(filePath);
                    filesChanged = true;
                    break;
                }
            }
        }
        if (gitChanged) {
            GitBlameService.getInstance(project).invalidateAll();
            scheduleRefreshAll(300, false);
        } else if (filesChanged) {
            scheduleRefreshAll(300, false);
        }
    }

    private static boolean sameFile(String vfsPath, Path filePath) {
        String normalized = filePath.toString().replace('\\', '/');
        return com.intellij.openapi.util.SystemInfo.isWindows
                ? normalized.equalsIgnoreCase(vfsPath)
                : normalized.equals(vfsPath);
    }

    private void attach(Editor editor) {
        if (editor == null || editor.getProject() != project || editor.isDisposed() || editors.containsKey(editor)) {
            return;
        }
        CaretListener caretListener = new CaretListener() {
            @Override
            public void caretPositionChanged(@NotNull CaretEvent event) {
                Caret caret = event.getCaret();
                if (caret != null && caret != editor.getCaretModel().getPrimaryCaret()) {
                    return;
                }
                updateEditor(editor, false);
            }

            @Override
            public void caretAdded(@NotNull CaretEvent event) {
                updateEditor(editor, false);
            }
        };
        DocumentListener documentListener = new DocumentListener() {
            @Override
            public void documentChanged(@NotNull DocumentEvent event) {
                if (editor.isDisposed()) {
                    return;
                }
                EditorState state = editors.get(editor);
                if (state == null) {
                    return;
                }
                state.seq++;
                if (state.filePath != null) {
                    GitBlameService.getInstance(project).invalidate(state.filePath);
                }
                removeInlay(state);
                scheduleRefreshAll(350, false);
            }
        };
        EditorState state = new EditorState(caretListener, documentListener);
        editors.put(editor, state);
        editor.getCaretModel().addCaretListener(caretListener);
        editor.getDocument().addDocumentListener(documentListener, this);
        updateEditor(editor, false);
    }

    private void detach(Editor editor) {
        EditorState state = editors.remove(editor);
        if (state == null) {
            return;
        }
        try {
            editor.getCaretModel().removeCaretListener(state.caretListener);
        } catch (Throwable ignored) {
        }
        try {
            editor.getDocument().removeDocumentListener(state.documentListener);
        } catch (Throwable ignored) {
        }
        removeInlay(state);
        if (!Objects.equals(state.text, "")) {
            state.text = "";
            GitStatusServiceEvents.publish(project);
        }
    }

    public void refreshAll() {
        refreshAllEditors(false);
    }

    public void refreshAllEditors(boolean forceReload) {
        if (project.isDisposed()) {
            return;
        }
        if (forceReload) {
            GitBlameService.getInstance(project).invalidateAll();
        }
        for (Editor editor : new ArrayList<>(editors.keySet())) {
            if (editor.isDisposed()) {
                editors.remove(editor);
                continue;
            }
            updateEditor(editor, forceReload);
        }
    }

    private void scheduleRefreshAll(long delayMs, boolean forceReload) {
        if (project.isDisposed()) {
            return;
        }
        alarm.cancelAllRequests();
        alarm.addRequest(() -> refreshAllEditors(forceReload), delayMs);
    }

    public String getCurrentBlameText(Editor editor) {
        if (editor == null) {
            return "";
        }
        EditorState state = editors.get(editor);
        return state == null ? "" : state.text;
    }

    public void updateEditor(Editor editor, boolean forceReload) {
        if (project.isDisposed() || editor.isDisposed()) {
            return;
        }
        EditorState state = editors.get(editor);
        if (state == null) {
            return;
        }
        GitToolBoxSettings settings = GitToolBoxSettings.getInstance(project);
        if (settings == null || !settings.getState().inlineBlameEnabled) {
            state.seq++;
            removeInlay(state);
            setText(state, "");
            return;
        }
        Document document = editor.getDocument();
        VirtualFile virtualFile = FileDocumentManager.getInstance().getFile(document);
        if (virtualFile == null || !virtualFile.isValid() || virtualFile.isDirectory() || !virtualFile.isInLocalFileSystem()) {
            state.seq++;
            state.filePath = null;
            removeInlay(state);
            setText(state, "");
            return;
        }
        Path file = virtualFile.toNioPath();
        state.filePath = file;
        Path repoRoot = GitRepoLocator.findRepoRoot(file);
        if (repoRoot == null) {
            state.seq++;
            removeInlay(state);
            setText(state, "");
            return;
        }
        int line = editor.getCaretModel().getLogicalPosition().line;
        long seq = ++state.seq;
        GitBlameService blameService = GitBlameService.getInstance(project);
        GitBlameService.CachedBlame cached = forceReload ? null : blameService.getCached(repoRoot, file);
        if (cached != null) {
            applyBlame(editor, state, seq, cached, line);
            return;
        }
        removeInlay(state);
        ApplicationManager.getApplication().executeOnPooledThread(() -> {
            GitBlameService.CachedBlame loaded = blameService.load(repoRoot, file, forceReload);
            ApplicationManager.getApplication().invokeLater(() -> {
                if (project.isDisposed() || editor.isDisposed() || state.seq != seq) {
                    return;
                }
                applyBlame(editor, state, seq, loaded, line);
            });
        });
    }

    private void applyBlame(Editor editor, EditorState state, long seq, GitBlameService.CachedBlame blame, int line) {
        if (project.isDisposed() || editor.isDisposed() || state.seq != seq) {
            return;
        }
        if (blame == null || !blame.success() || line < 0 || line >= blame.lines().size()) {
            removeInlay(state);
            setText(state, "");
            return;
        }
        GitToolBoxSettings settings = GitToolBoxSettings.getInstance(project);
        if (settings == null) {
            return;
        }
        GitBlameLine blameLine = blame.lines().get(line);
        String text = BlameTextFormatter.format(blameLine, settings.formatOptions(), System.currentTimeMillis());
        if (text.isEmpty()) {
            removeInlay(state);
            setText(state, "");
            return;
        }
        renderInlay(editor, state, line, text);
        setText(state, text);
    }

    private void renderInlay(Editor editor, EditorState state, int line, String text) {
        removeInlay(state);
        Document document = editor.getDocument();
        if (line < 0 || line >= document.getLineCount()) {
            return;
        }
        int offset = document.getLineEndOffset(line);
        try {
            Inlay inlay = editor.getInlayModel().addAfterLineEndElement(
                    offset, true, new InlineBlameRenderer(editor, text));
            state.inlay = inlay;
        } catch (Throwable ignored) {
        }
    }

    private static void removeInlay(EditorState state) {
        Inlay inlay = state.inlay;
        state.inlay = null;
        if (inlay != null && inlay.isValid()) {
            try {
                inlay.dispose();
            } catch (Throwable ignored) {
            }
        }
    }

    private void setText(EditorState state, String text) {
        if (!Objects.equals(state.text, text)) {
            state.text = text;
            GitStatusServiceEvents.publish(project);
        }
    }

    @Override
    public void dispose() {
        alarm.cancelAllRequests();
        for (Editor editor : new ArrayList<>(editors.keySet())) {
            detach(editor);
        }
        editors.clear();
    }
}
