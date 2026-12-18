package com.local.gittoolbox.ui;

import com.intellij.ide.projectView.PresentationData;
import com.intellij.ide.projectView.ProjectViewNode;
import com.intellij.ide.projectView.ProjectViewNodeDecorator;
import com.intellij.ide.projectView.impl.nodes.ProjectViewProjectNode;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.JBColor;
import com.intellij.ui.SimpleTextAttributes;
import com.local.gittoolbox.GitToolBoxBundle;
import com.local.gittoolbox.core.GitFileStatus;
import com.local.gittoolbox.core.GitRepoLocator;
import com.local.gittoolbox.core.GitStatusInfo;
import com.local.gittoolbox.core.GitStatusService;
import com.local.gittoolbox.settings.GitToolBoxSettings;
import org.jetbrains.annotations.NotNull;

import java.awt.Color;
import java.nio.file.Path;

/**
 * Decorates the Project view:
 * <ul>
 *   <li>colors file names according to their Git working tree status;</li>
 *   <li>shows the current branch and ahead/behind commit counts next to the project / repository root.</li>
 * </ul>
 */
public final class GitStatusProjectViewDecorator implements ProjectViewNodeDecorator {
    private static final Color MODIFIED = new JBColor(new Color(0x1565C0), new Color(0x64B5F6));
    private static final Color ADDED = new JBColor(new Color(0x2E7D32), new Color(0x81C784));
    private static final Color UNTRACKED = new JBColor(new Color(0x8D6E00), new Color(0xD4B85A));
    private static final Color DELETED = new JBColor(new Color(0x757575), new Color(0x9E9E9E));
    private static final Color RENAMED = new JBColor(new Color(0x00695C), new Color(0x4DB6AC));
    private static final Color CONFLICT = new JBColor(new Color(0xC62828), new Color(0xEF5350));

    private static final SimpleTextAttributes BRANCH_ATTRIBUTES =
            new SimpleTextAttributes(SimpleTextAttributes.STYLE_BOLD, new JBColor(new Color(0xD97706), new Color(0xFFA657)));
    private static final SimpleTextAttributes AHEAD_ACTIVE_ATTRIBUTES =
            new SimpleTextAttributes(SimpleTextAttributes.STYLE_BOLD, new JBColor(new Color(0xC2410C), new Color(0xFFA657)));
    private static final SimpleTextAttributes BEHIND_ACTIVE_ATTRIBUTES =
            new SimpleTextAttributes(SimpleTextAttributes.STYLE_BOLD, new JBColor(new Color(0x0369A1), new Color(0x7DD3FC)));
    private static final SimpleTextAttributes DIRTY_ATTRIBUTES =
            new SimpleTextAttributes(SimpleTextAttributes.STYLE_BOLD, new JBColor(new Color(0xD97706), new Color(0xFBBF24)));
    private static final SimpleTextAttributes MUTED_ATTRIBUTES =
            new SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, new JBColor(new Color(0x8A8F98), new Color(0x8A8F98)));
    // Deliberately not GRAYED_ATTRIBUTES: ProjectViewRenderer strips fragments from the first gray fragment
    // when grayed-text painting is disabled.
    private static final SimpleTextAttributes PATH_ATTRIBUTES =
            new SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, new JBColor(new Color(0x7A7F87), new Color(0x9AA0A6)));

    @Override
    public void decorate(@NotNull ProjectViewNode<?> node, @NotNull PresentationData data) {
        Project project = node.getProject();
        if (project == null || project.isDisposed()) {
            return;
        }
        GitToolBoxSettings settings = GitToolBoxSettings.getInstance(project);
        if (settings == null) {
            return;
        }
        GitToolBoxSettings.State state = settings.getState();
        VirtualFile virtualFile = node.getVirtualFile();

        if (state.projectViewBranchEnabled) {
            Path repoRoot = resolveRepoRootForNode(project, node, virtualFile);
            if (repoRoot != null) {
                decorateRepositorySummary(project, data, repoRoot);
            }
        }

        if (state.projectViewColorsEnabled) {
            decorateFileColor(project, virtualFile, data);
        }
    }

    private static Path resolveRepoRootForNode(Project project, ProjectViewNode<?> node, VirtualFile virtualFile) {
        if (node instanceof ProjectViewProjectNode) {
            VirtualFile baseDir = ProjectUtil.guessProjectDir(project);
            if (baseDir == null || !baseDir.isValid() || !baseDir.isInLocalFileSystem()) {
                return null;
            }
            return GitRepoLocator.findRepoRoot(baseDir.toNioPath());
        }
        if (virtualFile == null || !virtualFile.isValid() || !virtualFile.isDirectory()
                || !virtualFile.isInLocalFileSystem()) {
            return null;
        }
        Path dir = virtualFile.toNioPath().toAbsolutePath().normalize();
        Path root = GitRepoLocator.findRepoRoot(dir);
        if (root == null || !root.equals(dir)) {
            return null;
        }
        return root;
    }

    private static void decorateRepositorySummary(Project project, PresentationData data, Path repoRoot) {
        GitStatusService service = GitStatusService.getInstance(project);
        if (!service.isLoaded(repoRoot)) {
            return;
        }
        GitStatusInfo info = service.getStatus(repoRoot);
        if (info == null || info == GitStatusInfo.EMPTY) {
            return;
        }
        String branch = info.branch();
        if (branch == null || branch.isEmpty()) {
            branch = "HEAD";
        }
        appendSummary(data, branch, info);
        data.setTooltip(buildTooltip(branch, info));
    }

    private static void appendSummary(PresentationData data, String branch, GitStatusInfo info) {
        if (data.getColoredText().isEmpty()) {
            String name = data.getPresentableText();
            String location = data.getLocationString();
            data.clearText();
            if (name != null && !name.isEmpty()) {
                data.addText(name, SimpleTextAttributes.REGULAR_ATTRIBUTES);
            }
            if (location != null && !location.isEmpty()) {
                data.addText(" - " + location, PATH_ATTRIBUTES);
            }
            data.setLocationString(null);
        }
        String label = info.detached()
                ? branch + " " + GitToolBoxBundle.message("branch.detached")
                : branch;
        data.addText("  " + label, BRANCH_ATTRIBUTES);
        data.addText(" \u2191" + info.ahead(), info.ahead() > 0 ? AHEAD_ACTIVE_ATTRIBUTES : MUTED_ATTRIBUTES);
        data.addText(" \u2193" + info.behind(), info.behind() > 0 ? BEHIND_ACTIVE_ATTRIBUTES : MUTED_ATTRIBUTES);
        if (info.changedFiles() > 0) {
            data.addText(" \u25CF", DIRTY_ATTRIBUTES);
        }
    }

    private static String buildTooltip(String branch, GitStatusInfo info) {
        StringBuilder tooltip = new StringBuilder("<html><b>")
                .append(escape(GitToolBoxBundle.message("plugin.name"))).append("</b><br>");
        tooltip.append(escape(GitToolBoxBundle.message("tooltip.branch"))).append(escape(branch));
        if (info.detached()) {
            tooltip.append(" ").append(escape(GitToolBoxBundle.message("branch.detached")));
        }
        if (info.upstream() != null && !info.upstream().isEmpty()) {
            tooltip.append(" &rarr; ").append(escape(info.upstream()));
        }
        tooltip.append("<br>").append(escape(GitToolBoxBundle.message("decorator.toPush", "\u2191" + info.ahead())));
        tooltip.append("<br>").append(escape(GitToolBoxBundle.message("decorator.toPull", "\u2193" + info.behind())));
        if (info.changedFiles() > 0) {
            tooltip.append("<br>").append(escape(GitToolBoxBundle.message("tooltip.changedFiles", info.changedFiles())));
        }
        tooltip.append("</html>");
        return tooltip.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static void decorateFileColor(Project project, VirtualFile virtualFile, PresentationData data) {
        if (virtualFile == null || !virtualFile.isValid() || virtualFile.isDirectory()
                || !virtualFile.isInLocalFileSystem()) {
            return;
        }
        Path file = virtualFile.toNioPath();
        Path root = GitRepoLocator.findRepoRoot(file);
        if (root == null) {
            return;
        }
        String relative = root.relativize(file).toString().replace('\\', '/');
        GitFileStatus status = GitStatusService.getInstance(project).getFileStatus(root, relative);
        if (status == null) {
            return;
        }
        data.setForcedTextForeground(colorFor(status));
    }

    private static Color colorFor(GitFileStatus status) {
        return switch (status) {
            case MODIFIED -> MODIFIED;
            case ADDED -> ADDED;
            case UNTRACKED -> UNTRACKED;
            case DELETED -> DELETED;
            case RENAMED -> RENAMED;
            case CONFLICT -> CONFLICT;
        };
    }
}
