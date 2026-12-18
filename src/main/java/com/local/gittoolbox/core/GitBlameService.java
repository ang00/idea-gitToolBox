package com.local.gittoolbox.core;

import com.intellij.openapi.project.Project;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Project-level cache of blame data. All git invocations happen through {@link #load}
 * and are expected to be called off the EDT.
 */
public final class GitBlameService {
    public record CachedBlame(boolean success, List<GitBlameLine> lines, String error, long stamp) {
        public static final CachedBlame EMPTY = new CachedBlame(false, List.of(), "", Long.MIN_VALUE);
    }

    private final Project project;
    private final Map<Path, CachedBlame> cache = new ConcurrentHashMap<>();

    public GitBlameService(Project project) {
        this.project = project;
    }

    public static GitBlameService getInstance(Project project) {
        return project.getService(GitBlameService.class);
    }

    private static long stamp(Path file) {
        try {
            BasicFileAttributes attrs = Files.readAttributes(file, BasicFileAttributes.class);
            return attrs.lastModifiedTime().toMillis() * 31L + attrs.size();
        } catch (IOException e) {
            return Long.MIN_VALUE;
        }
    }

    /**
     * Returns cached blame only when the on-disk file is unchanged since it was loaded.
     */
    public CachedBlame getCached(Path repoRoot, Path file) {
        Path key = file.toAbsolutePath().normalize();
        CachedBlame cached = cache.get(key);
        if (cached == null) {
            return null;
        }
        long currentStamp = stamp(key);
        if (currentStamp == Long.MIN_VALUE || currentStamp != cached.stamp()) {
            cache.remove(key, cached);
            return null;
        }
        return cached;
    }

    /**
     * Loads blame, using the cache when the file is unchanged. Safe to call on a pooled thread.
     */
    public CachedBlame load(Path repoRoot, Path file, boolean force) {
        Path key = file.toAbsolutePath().normalize();
        long currentStamp = stamp(key);
        if (!force) {
            CachedBlame cached = cache.get(key);
            if (cached != null && cached.stamp() == currentStamp) {
                return cached;
            }
        }
        GitBlameLoader.BlameResult result = GitBlameLoader.load(repoRoot, key, GitExecutables.get(project), 20);
        CachedBlame entry = new CachedBlame(result.success(), List.copyOf(result.lines()), result.error(), currentStamp);
        if (currentStamp != Long.MIN_VALUE) {
            cache.put(key, entry);
        }
        return entry;
    }

    public void invalidate(Path file) {
        cache.remove(file.toAbsolutePath().normalize());
    }

    public void invalidateAll() {
        cache.clear();
    }
}
