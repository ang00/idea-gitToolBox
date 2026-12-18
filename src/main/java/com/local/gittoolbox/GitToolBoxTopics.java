package com.local.gittoolbox;

import com.intellij.util.messages.Topic;

public final class GitToolBoxTopics {
    public interface StateListener {
        void stateChanged();
    }

    public static final Topic<StateListener> STATE_CHANGED =
            Topic.create("GitToolBox.StateChanged", StateListener.class);

    private GitToolBoxTopics() {
    }
}
