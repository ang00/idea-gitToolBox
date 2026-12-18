package com.local.gittoolbox.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GitStatusParserTest {
    @Test
    public void parsesBranchAheadBehindAndChangedFiles() {
        String out = """
                # branch.oid 276cd83b4dea833942ae75dd6f6b8fff46c3bd64
                # branch.head feature/login
                # branch.upstream origin/feature/login
                # branch.ab +2 -3
                1 .M N... 100644 100644 100644 c0d0fb 000000 a.txt
                2 R. N... 100644 100644 100644 617807 617807 R100 renamed.txt\tb.txt
                ? c d.txt
                1 A. N... 000000 100644 100644 000000 587be6 staged.txt
                """;
        GitStatusInfo info = GitStatusParser.parse(out);
        assertEquals("feature/login", info.branch());
        assertEquals("origin/feature/login", info.upstream());
        assertEquals(2, info.ahead());
        assertEquals(3, info.behind());
        assertEquals(4, info.changedFiles());
        assertFalse(info.detached());
    }

    @Test
    public void parsesDetachedHead() {
        GitStatusInfo info = GitStatusParser.parse("""
                # branch.oid 276cd83b4dea833942ae75dd6f6b8fff46c3bd64
                # branch.head (detached)
                """);
        assertTrue(info.detached());
        assertEquals("276cd83b", info.branch());
        assertEquals(0, info.changedFiles());
    }

    @Test
    public void failedCommandProducesEmptyInfo() {
        assertEquals(GitStatusInfo.EMPTY, GitStatusParser.parseOrEmpty(new GitExecutor.Result(128, "", "fatal")));
        assertEquals(GitStatusInfo.EMPTY, GitStatusParser.parse(""));
    }
}
