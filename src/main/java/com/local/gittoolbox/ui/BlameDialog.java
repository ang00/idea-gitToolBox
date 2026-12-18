package com.local.gittoolbox.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import com.local.gittoolbox.GitToolBoxBundle;
import com.local.gittoolbox.core.DateText;
import com.local.gittoolbox.core.GitBlameLine;
import org.jetbrains.annotations.Nullable;

import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.nio.file.Path;
import java.util.List;

public final class BlameDialog extends DialogWrapper {
    private final Path file;
    private final List<GitBlameLine> blame;
    private final List<String> sourceLines;

    public BlameDialog(Project project, Path file, List<GitBlameLine> blame, List<String> sourceLines) {
        super(project, true);
        this.file = file;
        this.blame = blame;
        this.sourceLines = sourceLines;
        setTitle(GitToolBoxBundle.message("dialog.blame.heading", file.getFileName()));
        setModal(true);
        getOKAction().putValue(Action.NAME, GitToolBoxBundle.message("dialog.close"));
        init();
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        String[] columns = {
                GitToolBoxBundle.message("blame.column.lineNo"),
                GitToolBoxBundle.message("blame.column.author"),
                GitToolBoxBundle.message("blame.column.date"),
                GitToolBoxBundle.message("blame.column.commit"),
                GitToolBoxBundle.message("blame.column.summary"),
                GitToolBoxBundle.message("blame.column.source")
        };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        long now = System.currentTimeMillis();
        for (int i = 0; i < blame.size(); i++) {
            GitBlameLine line = blame.get(i);
            String author = line.uncommitted() ? GitToolBoxBundle.message("blame.you") : line.author();
            String date = DateText.relative(line.authorTimeMillis(), now)
                    + " (" + DateText.absolute(line.authorTimeMillis(), "yyyy-MM-dd HH:mm") + ")";
            String commit = line.uncommitted() ? GitToolBoxBundle.message("blame.uncommitted") : line.shortHash();
            String summary = line.uncommitted()
                    ? GitToolBoxBundle.message("blame.uncommittedChanges")
                    : line.summary();
            String source = i < sourceLines.size() ? sourceLines.get(i) : "";
            if (source.length() > 120) {
                source = source.substring(0, 120) + "\u2026";
            }
            model.addRow(new Object[]{i + 1, author, date, commit, summary, source});
        }
        JBTable table = new JBTable(model);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(210);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(260);
        table.getColumnModel().getColumn(5).setPreferredWidth(320);
        JBScrollPane scrollPane = new JBScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(1000, 560));
        return scrollPane;
    }

    @Override
    protected Action[] createActions() {
        return new Action[]{getOKAction()};
    }
}
