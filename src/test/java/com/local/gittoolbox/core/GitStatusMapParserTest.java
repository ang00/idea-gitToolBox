package com.local.gittoolbox.core;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class GitStatusMapParserTest {
    private static final String NUL = "\0";

    @Test
    public void parsesPorcelainV2Records() {
        String out = String.join(NUL,
                "1 .M N... 100644 100644 100644 c0d0fb c0d0fb src/Modified.java",
                "2 R. N... 100644 100644 100644 617807 617807 R100 src/New Name.java",
                "src/Old Name.java",
                "1 A. N... 000000 100644 100644 000000 587be6 src/Added.java",
                "? untracked file.txt",
                "! ignored.log",
                "u UU N... 100644 100644 100644 100644 a b c src/Conflict.java",
                "") + NUL;
        Map<String, GitFileStatus> map = GitStatusMapParser.parse(out);
        assertEquals(GitFileStatus.MODIFIED, map.get("src/Modified.java"));
        assertEquals(GitFileStatus.RENAMED, map.get("src/New Name.java"));
        assertEquals(GitFileStatus.DELETED, map.get("src/Old Name.java"));
        assertEquals(GitFileStatus.ADDED, map.get("src/Added.java"));
        assertEquals(GitFileStatus.UNTRACKED, map.get("untracked file.txt"));
        assertEquals(GitFileStatus.CONFLICT, map.get("src/Conflict.java"));
        assertFalse(map.containsKey("ignored.log"));
    }

    @Test
    public void mapsDeletedAndWorktreeChanges() {
        String out = "1 D. N... 100644 100644 000000 abc 000000 gone.txt" + NUL
                + "1 .D N... 100644 100644 100644 abc 000000 worktree-gone.txt" + NUL
                + "1 .A N... 000000 000000 100644 000000 abc weird.txt" + NUL;
        Map<String, GitFileStatus> map = GitStatusMapParser.parse(out);
        assertEquals(GitFileStatus.DELETED, map.get("gone.txt"));
        assertEquals(GitFileStatus.DELETED, map.get("worktree-gone.txt"));
        assertEquals(GitFileStatus.MODIFIED, map.get("weird.txt"));
    }
}
