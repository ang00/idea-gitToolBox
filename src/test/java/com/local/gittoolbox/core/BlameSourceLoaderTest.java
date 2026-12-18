package com.local.gittoolbox.core;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BlameSourceLoaderTest {
    @Test
    public void readsOnDiskSourceLinesIncludingEmptyLines() throws Exception {
        Path file = Files.createTempFile("gtb-blame-source", ".txt");
        try {
            Files.writeString(file, "disk first\r\ndisk second\n\n", StandardCharsets.UTF_8);

            List<String> lines = BlameSourceLoader.load(file);

            assertEquals(List.of("disk first", "disk second", ""), lines);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    public void missingFileProducesNoSourceLines() {
        assertTrue(BlameSourceLoader.load(Path.of("/definitely/missing/gtb-file.txt")).isEmpty());
    }
}
