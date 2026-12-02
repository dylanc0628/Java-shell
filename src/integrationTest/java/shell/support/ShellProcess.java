package shell.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Runs {@code shell.Main} in a child JVM with an explicit environment and a hard timeout.
 *
 * <p>Each call starts its own child process and holds no shared state, so calls may run concurrently. The child
 * JVM's classpath comes from the system property {@code shell.classpath}, which the integration test task sets.
 */
public final class ShellProcess {

    /** Default time allowed for one shell run: 20 seconds. */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(20);

    private ShellProcess() {}

    /**
     * Captured outcome of one shell run.
     *
     * @param stdout   everything the shell wrote to standard output, decoded as UTF-8
     * @param stderr   everything the shell wrote to standard error, decoded as UTF-8
     * @param exitCode the shell's exit status
     */
    public record Result(String stdout, String stderr, int exitCode) {}

    /**
     * Runs the shell with {@link #DEFAULT_TIMEOUT}. See {@link #run(Path, Map, String, Duration)} for the details.
     *
     * @param cwd   working directory of the child process
     * @param env   the complete child environment; nothing else is inherited
     * @param stdin text written to the shell's standard input, encoded as UTF-8, then closed
     * @return the captured stdout, stderr and exit code
     * @throws AssertionError           if the shell does not exit in time, or its output cannot be read
     * @throws IllegalStateException    if the system property {@code shell.classpath} is missing or blank
     * @throws UncheckedIOException     if the child process cannot be started
     */
    public static Result run(Path cwd, Map<String, String> env, String stdin) {
        return run(cwd, env, stdin, DEFAULT_TIMEOUT);
    }

    /**
     * Runs the shell: the child env is cleared and holds only {@code env}; stdin is written and closed; stdout and
     * stderr are drained concurrently. On timeout the process tree is killed and an {@link AssertionError} is thrown.
     *
     * <p>Complexity: O(n) in the size of the captured output, plus the wait time (at most {@code timeout}).
     *
     * @param cwd     working directory of the child process
     * @param env     the complete child environment; nothing else is inherited
     * @param stdin   text written to the shell's standard input, encoded as UTF-8, then closed. A write failure
     *                (for example, the shell already exited) is ignored, and the output is still checked
     * @param timeout maximum time to wait for the shell to exit
     * @return the captured stdout, stderr and exit code
     * @throws AssertionError        if the shell does not exit within {@code timeout} (the process tree is killed),
     *                               if the output cannot be read within 5 seconds of exit, or if the calling thread
     *                               is interrupted (the interrupt flag is restored)
     * @throws IllegalStateException if the system property {@code shell.classpath} is missing or blank
     * @throws UncheckedIOException  if the child process cannot be started
     */
    public static Result run(Path cwd, Map<String, String> env, String stdin, Duration timeout) {
        String classpath = System.getProperty("shell.classpath");
        if (classpath == null || classpath.isBlank()) {
            throw new IllegalStateException("system property shell.classpath is not set");
        }
        String java = System.getProperty("java.home") + "/bin/java";
        ProcessBuilder builder = new ProcessBuilder(java, "-cp", classpath, "shell.Main");
        builder.directory(cwd.toFile());
        builder.environment().clear();
        builder.environment().putAll(env);

        Process process;
        try {
            process = builder.start();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        CompletableFuture<String> out = drain(process.getInputStream());
        CompletableFuture<String> err = drain(process.getErrorStream());
        try {
            try (OutputStream in = process.getOutputStream()) {
                in.write(stdin.getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                // The shell may already have exited and closed its stdin; its output is still checked.
            }
            if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new AssertionError("shell did not exit within " + timeout);
            }
            return new Result(out.get(5, TimeUnit.SECONDS), err.get(5, TimeUnit.SECONDS), process.exitValue());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("interrupted while waiting for the shell", e);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException e) {
            throw new AssertionError("could not read the shell output", e);
        } finally {
            process.descendants().forEach(ProcessHandle::destroyForcibly);
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    private static CompletableFuture<String> drain(InputStream in) {
        return CompletableFuture.supplyAsync(() -> {
            try (in) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
