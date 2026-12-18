package com.local.gittoolbox.core;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Exercises the git parsing stack against real git repositories.
 */
public class GitRepoIntegrationTest {
    private Path tmp;
    private Path repo;

    @Before
    public void setUp() throws Exception {
        tmp = Files.createTempDirectory("gtb-test");
        repo = tmp.resolve("repo");
        Files.createDirectories(repo);
        git("init", "-q", "-b", "main");
        git("config", "user.name", "Alice");
        git("config", "user.email", "alice@example.com");
    }

    @After
    public void tearDown() throws Exception {
        if (tmp == null) {
            return;
        }
        try (Stream<Path> walk = Files.walk(tmp)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        }
    }

    private GitExecutor.Result git(String... args) {
        GitExecutor.Result r = GitExecutor.run(repo, 20, args);
        if (!r.isSuccess()) {
            throw new AssertionError("git " + String.join(" ", args) + " failed: " + r.errorMessage());
        }
        return r;
    }

    private void write(String name, String content) throws IOException {
        Files.writeString(repo.resolve(name), content);
    }

    @Test
    public void realBlameTracksAuthorsAndUncommittedLines() throws Exception {
        write("a.txt", "line1\nline2\n");
        git("add", "a.txt");
        git("commit", "-q", "-m", "initial commit");

        write("a.txt", "line1\nline2 by bob\nline3\n");
        git("config", "user.name", "Bob");
        git("config", "user.email", "bob@example.com");
        git("commit", "-q", "-am", "second commit");

        write("a.txt", "line1\nline2 by bob\nline3 changed\n");

        GitBlameLoader.BlameResult res = GitBlameLoader.load(repo, repo.resolve("a.txt"), "git", 20);
        assertTrue(res.success());
        List<GitBlameLine> lines = res.lines();
        assertEquals(3, lines.size());
        assertEquals("Alice", lines.get(0).author());
        assertEquals("initial commit", lines.get(0).summary());
        assertFalse(lines.get(0).uncommitted());
        assertEquals("Bob", lines.get(1).author());
        assertEquals("second commit", lines.get(1).summary());
        assertTrue(lines.get(2).uncommitted());
    }

    @Test
    public void blameFailsGracefullyForUntrackedFile() throws Exception {
        write("notes.txt", "hello\n");
        GitBlameLoader.BlameResult res = GitBlameLoader.load(repo, repo.resolve("notes.txt"), "git", 20);
        assertFalse(res.success());
        assertTrue(res.lines().isEmpty());
        assertFalse(res.error().isBlank());
    }

    @Test
    public void statusLoaderReportsBranchUpstreamAheadBehindAndDirtyCount() throws Exception {
        write("a.txt", "a\n");
        git("add", "a.txt");
        git("commit", "-q", "-m", "c1");

        Path origin = tmp.resolve("origin.git");
        git("init", "-q", "--bare", "-b", "main", origin.toString());
        git("remote", "add", "origin", origin.toString());
        git("push", "-q", "-u", "origin", "main");

        GitStatusInfo clean = GitStatusLoader.load(repo, "git", 20);
        assertEquals("main", clean.branch());
        assertEquals("origin/main", clean.upstream());
        assertEquals(0, clean.ahead());
        assertEquals(0, clean.behind());
        assertEquals(0, clean.changedFiles());

        write("a.txt", "a changed\n");
        write("new.txt", "new\n");
        GitStatusInfo dirty = GitStatusLoader.load(repo, "git", 20);
        assertEquals(2, dirty.changedFiles());

        git("add", "a.txt");
        git("commit", "-q", "-m", "c2");
        GitStatusInfo ahead = GitStatusLoader.load(repo, "git", 20);
        assertEquals(1, ahead.ahead());
        assertEquals(0, ahead.behind());
    }

    @Test
    public void statusMapLoaderClassifiesWorkingTreeFiles() throws Exception {
        write("a.txt", "a\n");
        write("b.txt", "b\n");
        git("add", ".");
        git("commit", "-q", "-m", "init");

        write("a.txt", "a modified\n");
        write("sp ace.txt", "untracked\n");
        git("mv", "b.txt", "renamed.txt");
        write("staged.txt", "staged\n");
        git("add", "staged.txt");

        Map<String, GitFileStatus> map = GitStatusMapLoader.load(repo, "git", 20);
        assertEquals(GitFileStatus.MODIFIED, map.get("a.txt"));
        assertEquals(GitFileStatus.UNTRACKED, map.get("sp ace.txt"));
        assertEquals(GitFileStatus.RENAMED, map.get("renamed.txt"));
        assertEquals(GitFileStatus.DELETED, map.get("b.txt"));
        assertEquals(GitFileStatus.ADDED, map.get("staged.txt"));
    }

    @Test
    public void lastCommitAndLogLoadersReturnMetadata() throws Exception {
        write("a.txt", "first\n");
        git("add", "a.txt");
        git("commit", "-q", "-m", "first commit");

        GitLastCommit first = GitLastCommitLoader.load(repo, "git", 20);
        assertNotNull(first);
        assertEquals("Alice", first.author());
        assertEquals("first commit", first.summary());

        git("config", "user.name", "Carol");
        git("config", "user.email", "carol@example.com");
        write("a.txt", "first\nsecond\n");
        git("commit", "-q", "-am", "second commit");

        GitLastCommit second = GitLastCommitLoader.load(repo, "git", 20);
        assertNotNull(second);
        assertEquals("Carol", second.author());
        assertEquals("second commit", second.summary());
        assertTrue(second.timeMillis() > 0);
        assertTrue(second.shortHash().length() >= 7);

        GitLogLoader.LogResult log = GitLogLoader.load(repo, "git", 10);
        assertTrue(log.success());
        assertTrue(log.output().contains("second commit"));
        assertTrue(log.output().contains("first commit"));
    }

    @Test
    public void executorReportsMissingGitBinaryGracefully() {
        GitExecutor.Result result = GitExecutor.run(repo, "definitely-not-a-git-binary", 5, "status");
        assertFalse(result.isSuccess());
        assertFalse(result.errorMessage().isBlank());
    }

    @Test
    public void repoLocatorFindsRootFromNestedDirectoriesAndFiles() throws Exception {
        Path nested = repo.resolve("src/main/java");
        Files.createDirectories(nested);
        Path file = nested.resolve("App.java");
        Files.writeString(file, "class App {}");
        assertEquals(repo.toRealPath(), GitRepoLocator.findRepoRoot(nested).toRealPath());
        assertEquals(repo.toRealPath(), GitRepoLocator.findRepoRoot(file).toRealPath());
        assertNull(GitRepoLocator.findRepoRoot(tmp));
        assertNotNull(GitRepoLocator.findRepoRoot(repo));
    }
}
