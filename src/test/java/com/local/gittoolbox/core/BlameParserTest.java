package com.local.gittoolbox.core;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BlameParserTest {
    private static final String SAMPLE = """
            276cd83b4dea833942ae75dd6f6b8fff46c3bd64 1 1 1
            author Alice
            author-mail <alice@example.com>
            author-time 1700000000
            author-tz +0800
            committer Alice
            committer-mail <alice@example.com>
            committer-time 1700000000
            committer-tz +0800
            summary initial commit
            boundary
            filename src/Main.java
            \tline one
            0000000000000000000000000000000000000000 2 2 1
            author Not Committed Yet
            author-mail <not.committed.yet>
            author-time 1700000100
            author-tz +0800
            committer Not Committed Yet
            committer-mail <not.committed.yet>
            committer-time 1700000100
            committer-tz +0800
            summary Version of src/Main.java from src/Main.java
            filename src/Main.java
            \tline two
            """;

    @Test
    public void parsesCommitMetadataAndUncommittedLines() {
        List<GitBlameLine> lines = BlameParser.parse(SAMPLE);
        assertEquals(2, lines.size());

        GitBlameLine first = lines.get(0);
        assertEquals("276cd83b4dea833942ae75dd6f6b8fff46c3bd64", first.commitHash());
        assertEquals("276cd83b", first.shortHash());
        assertEquals("Alice", first.author());
        assertEquals(1700000000000L, first.authorTimeMillis());
        assertEquals("initial commit", first.summary());
        assertEquals("src/Main.java", first.filename());
        assertFalse(first.uncommitted());

        GitBlameLine second = lines.get(1);
        assertTrue(second.uncommitted());
        assertEquals("Not Committed Yet", second.author());
    }

    @Test
    public void handlesEmptyOutput() {
        assertTrue(BlameParser.parse("").isEmpty());
        assertTrue(BlameParser.parse(null).isEmpty());
    }

    @Test
    public void handlesContentLinesStartingWithSpacesOrTabs() {
        String out = """
                abcdef0123456789abcdef0123456789abcdef01 1 1 1
                author Bob
                author-time 100
                summary msg with spaces
                filename f.txt
                \t\tindented content
                """;
        List<GitBlameLine> lines = BlameParser.parse(out);
        assertEquals(1, lines.size());
        assertEquals("msg with spaces", lines.get(0).summary());
    }
}
