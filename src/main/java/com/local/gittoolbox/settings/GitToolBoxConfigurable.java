package com.local.gittoolbox.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import com.intellij.util.ui.JBUI;
import com.local.gittoolbox.GitToolBoxTopics;
import com.local.gittoolbox.core.AutoFetchService;
import com.local.gittoolbox.core.GitBlameService;
import com.local.gittoolbox.ui.InlineBlameManager;
import org.jetbrains.annotations.Nullable;

import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.time.format.DateTimeFormatter;

public final class GitToolBoxConfigurable implements Configurable {
    private final Project project;

    private JCheckBox inlineBlameCheck;
    private JCheckBox showAuthorCheck;
    private JCheckBox showDateCheck;
    private JCheckBox showMessageCheck;
    private JCheckBox relativeDateCheck;
    private JBTextField datePatternField;
    private JBTextField maxMessageLengthField;
    private JCheckBox projectViewColorsCheck;
    private JCheckBox projectViewBranchCheck;
    private JCheckBox autoFetchCheck;
    private JBTextField autoFetchIntervalField;
    private JPanel panel;

    public GitToolBoxConfigurable(Project project) {
        this.project = project;
    }

    @Override
    public String getDisplayName() {
        return "GitToolBox Lite";
    }

    @Override
    public @Nullable JComponent createComponent() {
        inlineBlameCheck = new JBCheckBox("Enable inline blame in the editor");
        showAuthorCheck = new JBCheckBox("Show author");
        showDateCheck = new JBCheckBox("Show date");
        showMessageCheck = new JBCheckBox("Show commit message");
        relativeDateCheck = new JBCheckBox("Use relative time (e.g. 5 minutes ago)");
        datePatternField = new JBTextField();
        maxMessageLengthField = new JBTextField();
        projectViewColorsCheck = new JBCheckBox("Color file names in the Project view by Git status");
        projectViewBranchCheck = new JBCheckBox("Show branch and ahead/behind counts in the Project view");
        autoFetchCheck = new JBCheckBox("Fetch all repositories automatically in background");
        autoFetchIntervalField = new JBTextField();

        panel = FormBuilder.createFormBuilder()
                .addComponent(inlineBlameCheck)
                .addComponent(showAuthorCheck, 1)
                .addComponent(showDateCheck, 1)
                .addComponent(showMessageCheck, 1)
                .addLabeledComponent("Date pattern (java.time format):", datePatternField, 1)
                .addComponent(relativeDateCheck, 1)
                .addLabeledComponent("Max commit message length (0 = unlimited):", maxMessageLengthField, 1)
                .addComponent(projectViewColorsCheck)
                .addComponent(projectViewBranchCheck)
                .addComponent(autoFetchCheck)
                .addLabeledComponent("Auto fetch interval (minutes):", autoFetchIntervalField, 1)
                .addComponentFillVertically(new JPanel(), 0)
                .getPanel();
        panel.setBorder(JBUI.Borders.empty(10));
        reset();
        return panel;
    }

    @Override
    public boolean isModified() {
        GitToolBoxSettings.State state = GitToolBoxSettings.getInstance(project).getState();
        if (panel == null) {
            return false;
        }
        return inlineBlameCheck.isSelected() != state.inlineBlameEnabled
                || showAuthorCheck.isSelected() != state.showAuthor
                || showDateCheck.isSelected() != state.showDate
                || showMessageCheck.isSelected() != state.showMessage
                || relativeDateCheck.isSelected() != state.relativeDate
                || !datePatternField.getText().equals(state.datePattern)
                || !maxMessageLengthField.getText().trim().equals(String.valueOf(state.maxMessageLength))
                || projectViewColorsCheck.isSelected() != state.projectViewColorsEnabled
                || projectViewBranchCheck.isSelected() != state.projectViewBranchEnabled
                || autoFetchCheck.isSelected() != state.autoFetchEnabled
                || !autoFetchIntervalField.getText().trim().equals(String.valueOf(state.autoFetchIntervalMinutes));
    }

    @Override
    public void apply() throws ConfigurationException {
        if (panel == null) {
            return;
        }
        int maxLength = parseInt(maxMessageLengthField.getText(), 0, 10000, "Max commit message length");
        int interval = parseInt(autoFetchIntervalField.getText(), 1, 1440, "Auto fetch interval");
        String pattern = datePatternField.getText().trim();
        if (pattern.isEmpty()) {
            pattern = "yyyy-MM-dd HH:mm";
        }
        try {
            DateTimeFormatter.ofPattern(pattern);
        } catch (RuntimeException e) {
            throw new ConfigurationException("Invalid date pattern: " + e.getMessage(), "GitToolBox Lite Settings");
        }
        GitToolBoxSettings.State state = GitToolBoxSettings.getInstance(project).getState();
        state.inlineBlameEnabled = inlineBlameCheck.isSelected();
        state.showAuthor = showAuthorCheck.isSelected();
        state.showDate = showDateCheck.isSelected();
        state.showMessage = showMessageCheck.isSelected();
        state.relativeDate = relativeDateCheck.isSelected();
        state.datePattern = pattern;
        state.maxMessageLength = maxLength;
        state.projectViewColorsEnabled = projectViewColorsCheck.isSelected();
        state.projectViewBranchEnabled = projectViewBranchCheck.isSelected();
        state.autoFetchEnabled = autoFetchCheck.isSelected();
        state.autoFetchIntervalMinutes = interval;

        InlineBlameManager.getInstance(project).refreshAll();
        AutoFetchService.getInstance(project).settingsChanged();
        GitStatusServiceRefresh.refreshProjectViewIfNeeded(project);
        if (!project.isDisposed()) {
            project.getMessageBus().syncPublisher(GitToolBoxTopics.STATE_CHANGED).stateChanged();
        }
    }

    @Override
    public void reset() {
        if (panel == null) {
            return;
        }
        GitToolBoxSettings.State state = GitToolBoxSettings.getInstance(project).getState();
        inlineBlameCheck.setSelected(state.inlineBlameEnabled);
        showAuthorCheck.setSelected(state.showAuthor);
        showDateCheck.setSelected(state.showDate);
        showMessageCheck.setSelected(state.showMessage);
        relativeDateCheck.setSelected(state.relativeDate);
        datePatternField.setText(state.datePattern == null ? "yyyy-MM-dd HH:mm" : state.datePattern);
        maxMessageLengthField.setText(String.valueOf(state.maxMessageLength));
        projectViewColorsCheck.setSelected(state.projectViewColorsEnabled);
        projectViewBranchCheck.setSelected(state.projectViewBranchEnabled);
        autoFetchCheck.setSelected(state.autoFetchEnabled);
        autoFetchIntervalField.setText(String.valueOf(state.autoFetchIntervalMinutes));
    }

    @Override
    public void disposeUIResources() {
        panel = null;
    }

    private static int parseInt(String text, int min, int max, String label) throws ConfigurationException {
        try {
            int value = Integer.parseInt(text.trim());
            if (value < min || value > max) {
                throw new ConfigurationException(label + " must be between " + min + " and " + max + ".", "GitToolBox Lite Settings");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ConfigurationException(label + " must be a number.", "GitToolBox Lite Settings");
        }
    }
}
