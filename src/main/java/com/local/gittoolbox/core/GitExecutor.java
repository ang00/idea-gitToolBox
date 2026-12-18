package com.local.gittoolbox.core;

import com.local.gittoolbox.GitToolBoxBundle;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Small, dependency-free wrapper around the git command line client.
 */
public final class GitExecutor {
    public static final String DEFAULT_EXECUTABLE = "git";

    private GitExecutor() {
    }

    public record Result(int exitCode, String stdout, String stderr) {
        public boolean isSuccess() {
            return exitCode == 0;
        }

        public String errorMessage() {
            String err = stderr == null ? "" : stderr.trim();
            if (!err.isEmpty()) {
                return err;
            }
            String out = stdout == null ? "" : stdout.trim();
            return out.isEmpty() ? GitToolBoxBundle.message("git.error.exitCode", exitCode) : out;
        }
    }

    public static Result run(Path workDir, long timeoutSeconds, String... args) {
        return run(workDir, DEFAULT_EXECUTABLE, timeoutSeconds, args);
    }

    public static Result run(Path workDir, String executable, long timeoutSeconds, String... args) {
        List<String> command = new ArrayList<>();
        command.add(executable == null || executable.isBlank() ? DEFAULT_EXECUTABLE : executable);
        command.addAll(Arrays.asList(args));
        ProcessBuilder pb = new ProcessBuilder(command);
        if (workDir != null) {
            pb.directory(workDir.toFile());
        }
        pb.environment().put("GIT_TERMINAL_PROMPT", "0");
        pb.environment().put("GIT_OPTIONAL_LOCKS", "0");
        Process process;
        try {
            process = pb.start();
        } catch (Exception e) {
            return new Result(-1, "", GitToolBoxBundle.message("git.error.startFailed", e.getMessage()));
        }
        try {
            process.getOutputStream().close();
        } catch (Exception ignored) {
        }
        CompletableFuture<String> stdoutFuture = readAsync(process.getInputStream());
        CompletableFuture<String> stderrFuture = readAsync(process.getErrorStream());
        try {
            boolean finished = process.waitFor(Math.max(1, timeoutSeconds), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                process.waitFor(2, TimeUnit.SECONDS);
                return new Result(-1, "", GitToolBoxBundle.message("git.error.timeout", timeoutSeconds));
            }
            String stdout = stdoutFuture.get(3, TimeUnit.SECONDS);
            String stderr = stderrFuture.get(3, TimeUnit.SECONDS);
            return new Result(process.exitValue(), stdout, stderr);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
            return new Result(-1, "", GitToolBoxBundle.message("git.error.interrupted"));
        } catch (Exception e) {
            process.destroyForcibly();
            return new Result(-1, "", GitToolBoxBundle.message("git.error.failed", e.getMessage()));
        }
    }

    private static CompletableFuture<String> readAsync(InputStream in) {
        CompletableFuture<String> future = new CompletableFuture<>();
        Thread t = new Thread(() -> {
            try (InputStream stream = in) {
                future.complete(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        }, "gittoolbox-stream-reader");
        t.setDaemon(true);
        t.start();
        return future;
    }
}
