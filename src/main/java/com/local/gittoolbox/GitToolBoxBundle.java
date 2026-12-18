package com.local.gittoolbox;

import com.intellij.DynamicBundle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.PropertyKey;

/**
 * Localized messages for GitToolBox Lite. Default bundle is English, with Simplified Chinese,
 * Traditional Chinese, Japanese, Korean, Russian, Spanish and Portuguese bundles.
 */
public final class GitToolBoxBundle extends DynamicBundle {
    public static final String BUNDLE = "messages.GitToolBoxBundle";
    private static final GitToolBoxBundle INSTANCE = new GitToolBoxBundle();

    private GitToolBoxBundle() {
        super(GitToolBoxBundle.class, BUNDLE);
    }

    public static String message(@NotNull @PropertyKey(resourceBundle = BUNDLE) String key, Object... params) {
        return INSTANCE.getMessage(key, params);
    }
}
