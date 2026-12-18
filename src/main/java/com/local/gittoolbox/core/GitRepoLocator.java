package com.local.gittoolbox.core;

import java.nio.file.Files;
import java.nio.file.Path;

public final class GitRepoLocator {
    private GitRepoLocator() {
    }

    /**
     * Walks up from the given path looking for a .git directory or file (worktrees/submodules).
     */
    public static Path findRepoRoot(Path start) {
        if (start == null) {
            return null;
        }
        Path current = Files.isDirectory(start) ? start.toAbsolutePath().normalize() : start.toAbsolutePath().normalize().getParent();
        while (current != null) {
            if (Files.exists(current.resolve(".git"))) {
                return current;
            }
            current = current.getParent();
        }
        return null;
    }
}
