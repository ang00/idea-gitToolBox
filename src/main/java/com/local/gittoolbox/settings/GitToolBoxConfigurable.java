package com.local.gittoolbox.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import com.intellij.util.ui.JBUI;
import com.local.gittoolbox.GitToolBoxBundle;
import com.local.gittoolbox.GitToolBoxTopics;
import com.local.gittoolbox.core.AutoFetchService;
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
        return GitToolBoxBundle.message("settings.displayName");
    }

    @Override
    public @Nullable JComponent createComponent() {
        inlineBlameCheck = new JBCheckBox(GitToolBoxBundle.message("settings.inlineBlame"));
        showAuthorCheck = new JBCheckBox(GitToolBoxBundle.message("settings.showAuthor"));
        showDateCheck = new JBCheckBox(GitToolBoxBundle.message("settings.showDate"));
        showMessageCheck = new JBCheckBox(GitToolBoxBundle.message("settings.showMessage"));
        relativeDateCheck = new JBCheckBox(GitToolBoxBundle.message("settings.relativeDate"));
        datePatternField = new JBTextField();
        maxMessageLengthField = new JBTextField();
        projectViewColorsCheck = new JBCheckBox(GitToolBoxBundle.message("settings.projectViewColors"));
        projectViewBranchCheck = new JBCheckBox(GitToolBoxBundle.message("settings.projectViewBranch"));
        autoFetchCheck = new JBCheckBox(GitToolBoxBundle.message("settings.autoFetch"));
        autoFetchIntervalField = new JBTextField();

        panel = FormBuilder.createFormBuilder()
                .addComponent(inlineBlameCheck)
                .addComponent(showAuthorCheck, 1)
                .addComponent(showDateCheck, 1)
                .addComponent(showMessageCheck, 1)
                .addLabeledComponent(GitToolBoxBundle.message("settings.datePatternLabel"), datePatternField, 1)
                .addComponent(relativeDateCheck, 1)
                .addLabeledComponent(GitToolBoxBundle.message("settings.maxMessageLengthLabel"),
                        maxMessageLengthField, 1)
                .addComponent(projectViewColorsCheck)
                .addComponent(projectViewBranchCheck)
                .addComponent(autoFetchCheck)
                .addLabeledComponent(GitToolBoxBundle.message("settings.autoFetchIntervalLabel"),
                        autoFetchIntervalField, 1)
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
        String settingsTitle = GitToolBoxBundle.message("settings.title");
        int maxLength = parseInt(maxMessageLengthField.getText(), 0, 10000,
                GitToolBoxBundle.message("settings.error.maxMessageLength"), settingsTitle);
        int interval = parseInt(autoFetchIntervalField.getText(), 1, 1440,
                GitToolBoxBundle.message("settings.error.autoFetchInterval"), settingsTitle);
        String pattern = datePatternField.getText().trim();
        if (pattern.isEmpty()) {
            pattern = "yyyy-MM-dd HH:mm";
        }
        try {
            DateTimeFormatter.ofPattern(pattern);
        } catch (RuntimeException e) {
            throw new ConfigurationException(
                    GitToolBoxBundle.message("settings.error.invalidDatePattern", e.getMessage()), settingsTitle);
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

    private static int parseInt(String text, int min, int max, String label, String title)
            throws ConfigurationException {
        try {
            int value = Integer.parseInt(text.trim());
            if (value < min || value > max) {
                throw new ConfigurationException(
                        GitToolBoxBundle.message("settings.error.range", label, min, max), title);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ConfigurationException(
                    GitToolBoxBundle.message("settings.error.number", label), title);
        }
    }
}
