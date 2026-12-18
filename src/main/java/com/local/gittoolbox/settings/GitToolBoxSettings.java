package com.local.gittoolbox.settings;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.xmlb.XmlSerializerUtil;
import com.local.gittoolbox.core.BlameFormatOptions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@State(name = "GitToolBoxLiteSettings", storages = @Storage("gittoolbox-lite.xml"))
public final class GitToolBoxSettings implements PersistentStateComponent<GitToolBoxSettings.State> {
    public static final class State {
        public boolean inlineBlameEnabled = true;
        public boolean showAuthor = true;
        public boolean showDate = true;
        public boolean showMessage = true;
        public boolean relativeDate = true;
        public String datePattern = "yyyy-MM-dd HH:mm";
        public int maxMessageLength = 100;
        public boolean projectViewColorsEnabled = true;
        public boolean projectViewBranchEnabled = true;
        public boolean autoFetchEnabled = false;
        public int autoFetchIntervalMinutes = 5;

        public State copy() {
            State copy = new State();
            XmlSerializerUtil.copyBean(this, copy);
            return copy;
        }
    }

    private State state = new State();

    public static GitToolBoxSettings getInstance(@NotNull Project project) {
        return project.getService(GitToolBoxSettings.class);
    }

    @Override
    public @Nullable State getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull State state) {
        this.state = state;
    }

    public void setState(State newState) {
        this.state = newState;
    }

    public BlameFormatOptions formatOptions() {
        State s = state;
        return new BlameFormatOptions(
                s.showAuthor,
                s.showDate,
                s.showMessage,
                s.relativeDate,
                s.datePattern == null ? "yyyy-MM-dd HH:mm" : s.datePattern,
                Math.max(0, s.maxMessageLength));
    }
}
