package com.local.gittoolbox.ui;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.popup.JBPopup;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.local.gittoolbox.GitActions;
import com.local.gittoolbox.GitToolBoxBundle;
import com.local.gittoolbox.core.DateText;
import com.local.gittoolbox.core.GitLastCommit;
import com.local.gittoolbox.core.GitStatusInfo;
import com.local.gittoolbox.core.GitStatusService;
import com.local.gittoolbox.settings.GitToolBoxSettings;
import git4idea.GitBranch;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryManager;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.List;

final class GitToolBoxPopup {
    private GitToolBoxPopup() {
    }

    static void show(Project project, Component anchor, MouseEvent event) {
        if (project == null || project.isDisposed()) {
            return;
        }
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(JBUI.Borders.empty(10));
        panel.setBackground(JBUI.CurrentTheme.Popup.BACKGROUND);

        String html = buildHtml(project);
        JBLabel infoLabel = new JBLabel(html);
        panel.add(infoLabel, BorderLayout.CENTER);

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));

        GitToolBoxSettings settings = GitToolBoxSettings.getInstance(project);
        JBCheckBox inlineCheck = new JBCheckBox(GitToolBoxBundle.message("popup.inlineBlame"), settings.getState().inlineBlameEnabled);
        inlineCheck.setOpaque(false);
        inlineCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
        inlineCheck.addActionListener(e -> {
            settings.getState().inlineBlameEnabled = inlineCheck.isSelected();
            InlineBlameManager.getInstance(project).refreshAll();
            StatusBarUpdater.update(project);
        });
        south.add(inlineCheck);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        JBPopup[] holder = new JBPopup[1];
        buttons.add(button(GitToolBoxBundle.message("button.fetch"), () -> {
            close(holder);
            GitActions.fetchAll(project);
        }));
        buttons.add(button(GitToolBoxBundle.message("button.pull"), () -> {
            close(holder);
            GitActions.pull(project);
        }));
        buttons.add(button(GitToolBoxBundle.message("button.push"), () -> {
            close(holder);
            GitActions.push(project);
        }));
        buttons.add(button(GitToolBoxBundle.message("button.blame"), () -> {
            close(holder);
            GitActions.showBlame(project);
        }));
        buttons.add(button(GitToolBoxBundle.message("button.log"), () -> {
            close(holder);
            GitActions.showLog(project);
        }));
        buttons.add(button(GitToolBoxBundle.message("button.settings"), () -> {
            close(holder);
            GitActions.openSettings(project);
        }));
        south.add(buttons);
        panel.add(south, BorderLayout.SOUTH);

        holder[0] = JBPopupFactory.getInstance()
                .createComponentPopupBuilder(panel, null)
                .setTitle(GitToolBoxBundle.message("popup.title"))
                .setResizable(false)
                .setMovable(false)
                .setRequestFocus(true)
                .setCancelOnClickOutside(true)
                .createPopup();
        holder[0].show(new com.intellij.ui.awt.RelativePoint(anchor, new java.awt.Point(0, 0)));
    }

    private static void close(JBPopup[] holder) {
        if (holder[0] != null) {
            holder[0].closeOk(null);
        }
    }

    private static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    private static String buildHtml(Project project) {
        GitStatusService service = GitStatusService.getInstance(project);
        GitRepository repo = GitActions.activeRepository(project);
        StringBuilder html = new StringBuilder("<html><body style='width: 420px'>");
        if (repo == null) {
            html.append("<b>").append(GitToolBoxBundle.message("popup.noRepository")).append("</b>");
        } else {
            Path root = repo.getRoot().toNioPath();
            GitStatusInfo info = service.getStatus(root);
            String branch = info.branch();
            if (branch == null || branch.isEmpty()) {
                GitBranch current = repo.getCurrentBranch();
                branch = current == null ? "HEAD" : current.getName();
            }
            html.append("<b>").append(GitToolBoxBundle.message("popup.title")).append("</b><br>");
            html.append("<b>").append(GitToolBoxBundle.message("popup.branch")).append("</b> ")
                    .append(GitToolBoxStatusWidget.escape(branch));
            if (info.detached()) {
                html.append(" ").append(GitToolBoxStatusWidget.escape(GitToolBoxBundle.message("branch.detached")));
            }
            html.append("<br>");
            if (info.upstream() != null && !info.upstream().isEmpty()) {
                html.append("<b>").append(GitToolBoxBundle.message("popup.upstream")).append("</b> ")
                        .append(GitToolBoxStatusWidget.escape(info.upstream())).append("<br>");
            }
            html.append("<b>").append(GitToolBoxBundle.message("popup.aheadBehind")).append("</b> ")
                    .append(info.ahead()).append(" / ").append(info.behind()).append("<br>");
            html.append("<b>").append(GitToolBoxBundle.message("popup.changedFiles")).append("</b> ")
                    .append(info.changedFiles()).append("<br>");
            GitLastCommit last = service.getLastCommit(root);
            if (last != null) {
                html.append("<b>").append(GitToolBoxBundle.message("popup.lastCommit")).append("</b> ")
                        .append(GitToolBoxStatusWidget.escape(last.shortHash()))
                        .append(" &middot; ").append(GitToolBoxStatusWidget.escape(last.author()))
                        .append(", ").append(GitToolBoxStatusWidget.escape(
                                DateText.relative(last.timeMillis(), System.currentTimeMillis())))
                        .append("<br>&nbsp;&nbsp;").append(GitToolBoxStatusWidget.escape(last.summary())).append("<br>");
            }
            Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
            String blame = editor == null ? "" : InlineBlameManager.getInstance(project).getCurrentBlameText(editor);
            if (!blame.isEmpty()) {
                html.append("<b>").append(GitToolBoxBundle.message("popup.currentLine")).append("</b> ")
                        .append(GitToolBoxStatusWidget.escape(blame)).append("<br>");
            }
            if (service.getLastCommit(root) == null && info.changedFiles() == 0 && info.branch().isEmpty()) {
                html.append("<i>").append(GitToolBoxBundle.message("popup.loading")).append("</i>");
            }
        }
        html.append("</body></html>");
        return html.toString();
    }
}
