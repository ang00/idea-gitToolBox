package com.local.gittoolbox.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBScrollPane;
import com.local.gittoolbox.GitToolBoxBundle;
import org.jetbrains.annotations.Nullable;

import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import java.awt.Dimension;
import java.awt.Font;

public final class GitLogDialog extends DialogWrapper {
    private final String logText;

    public GitLogDialog(Project project, String logText) {
        super(project, true);
        this.logText = logText;
        setTitle(GitToolBoxBundle.message("dialog.log.title"));
        setModal(true);
        getOKAction().putValue(Action.NAME, GitToolBoxBundle.message("dialog.close"));
        init();
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        JTextArea area = new JTextArea(logText);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setCaretPosition(0);
        JBScrollPane scrollPane = new JBScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(920, 560));
        return scrollPane;
    }

    @Override
    protected Action[] createActions() {
        return new Action[]{getOKAction()};
    }
}
