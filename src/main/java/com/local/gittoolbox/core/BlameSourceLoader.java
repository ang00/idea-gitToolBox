package com.local.gittoolbox.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Reads the exact on-disk source lines used to produce Git blame.
 */
public final class BlameSourceLoader {
    private BlameSourceLoader() {
    }

    public static List<String> load(Path file) {
        if (file == null) {
            return List.of();
        }
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ignored) {
            return List.of();
        }
    }
}
