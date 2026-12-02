package shell.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Runs the installed start script ({@code ${shell.installDir}/bin/java-shell}) as a black box.
 *
 * <p>Each run starts a fresh process with a cleared environment. The child gets only three variables:
 * {@code JAVA_HOME} (the test JVM's {@code java.home}, so the Gradle start script can find a JDK), {@code PATH}
 * ({@code helperBinDir:/bin:/usr/bin}) and {@code HOME}. Nothing else from the developer's environment leaks in.
 *
 * <p>Stdin is written on a daemon thread and then closed, so a payload larger than the pipe buffer cannot block the
 * caller. Stdout and stderr are drained concurrently, each decoded as UTF-8. If the shell exits before it reads all
 * of its input, the write error is ignored; the caller's assertions on stdout, stderr and the exit code report the
 * real failure.
 *
 * <p>If the process does not exit within the timeout, it is killed and the call throws {@link AssertionError}. The
 * wait after the kill is bounded too (10 seconds), so a process that survives the kill fails the test instead of
 * hanging it. Each call is independent and holds no state, so calls may run on different threads.
 */
public final class InstalledShell {

    /**
     * Captured result of one shell run.
     *
     * @param stdout   everything the shell wrote to stdout, decoded as UTF-8
     * @param stderr   everything the shell wrote to stderr, decoded as UTF-8
     * @param exitCode the process exit value; a result is only returned when the process exited within the timeout
     */
    public record Result(String stdout, String stderr, int exitCode) {}

    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration KILL_TIMEOUT = Duration.ofSeconds(10);

    private InstalledShell() {}

    /**
     * Runs the shell with the given stdin and the default timeout of 20 seconds.
     *
     * <p>The shell's current directory is {@code workDir}, and {@code PATH} is {@code helperBinDir:/bin:/usr/bin}.
     *
     * @param stdin        text written to the shell's stdin, then closed
     * @param workDir      existing directory the shell starts in
     * @param helperBinDir directory searched first on {@code PATH}, for test helper scripts
     * @param home         value of {@code HOME} for the shell
     * @return the captured stdout, stderr and exit code
     * @throws IOException          if the start script cannot be started
     * @throws InterruptedException if the calling thread is interrupted while waiting
     * @throws AssertionError       if the shell does not exit within the timeout (see the class description)
     */
    public static Result run(String stdin, Path workDir, Path helperBinDir, Path home)
            throws IOException, InterruptedException {
        return run(stdin, workDir, helperBinDir, home, DEFAULT_TIMEOUT);
    }

    /**
     * Runs the shell with the given stdin and an explicit timeout. Environment and I/O handling are the same as
     * {@link #run(String, Path, Path, Path)}.
     *
     * @param stdin        text written to the shell's stdin, then closed
     * @param workDir      existing directory the shell starts in
     * @param helperBinDir directory searched first on {@code PATH}, for test helper scripts
     * @param home         value of {@code HOME} for the shell
     * @param timeout      maximum time to wait for the shell to exit; must be positive
     * @return the captured stdout, stderr and exit code
     * @throws IOException          if the start script cannot be started
     * @throws InterruptedException if the calling thread is interrupted while waiting
     * @throws AssertionError       if the shell does not exit within {@code timeout}; the process is killed first, and
     *                              the message says whether the kill succeeded
     * @throws IllegalStateException if the system property {@code shell.installDir} is not set
     */
    public static Result run(String stdin, Path workDir, Path helperBinDir, Path home, Duration timeout)
            throws IOException, InterruptedException {
        String installDir = System.getProperty("shell.installDir");
        if (installDir == null) {
            throw new IllegalStateException("system property shell.installDir is not set");
        }
        Path script = Path.of(installDir, "bin", "java-shell");

        ProcessBuilder builder = new ProcessBuilder(script.toString());
        builder.directory(workDir.toFile());
        Map<String, String> env = builder.environment();
        env.clear();
        env.put("JAVA_HOME", System.getProperty("java.home"));
        env.put("PATH", helperBinDir + ":/bin:/usr/bin");
        env.put("HOME", home.toString());

        Process process = builder.start();
        CompletableFuture<String> out = drain(process.getInputStream());
        CompletableFuture<String> err = drain(process.getErrorStream());
        feed(process.getOutputStream(), stdin);

        if (!process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
            process.destroyForcibly();
            if (!process.waitFor(KILL_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)) {
                throw new AssertionError("java-shell did not exit within "
                        + timeout
                        + " and could not be killed within "
                        + KILL_TIMEOUT);
            }
            throw new AssertionError("java-shell did not exit within "
                    + timeout
                    + "; stdin was <"
                    + stdin
                    + ">, stdout so far <"
                    + out.getNow("")
                    + ">");
        }
        return new Result(out.join(), err.join(), process.exitValue());
    }

    /**
     * Runs the shell with the default timeout, using {@code bin}, {@code home} and {@code work} subdirectories of
     * {@code tempDir}. The directories are created if missing, and an existing one is reused.
     *
     * @param stdin   text written to the shell's stdin, then closed
     * @param tempDir directory that holds the {@code bin}, {@code home} and {@code work} subdirectories
     * @return the captured stdout, stderr and exit code
     * @throws IOException          if a directory cannot be created or the start script cannot be started
     * @throws InterruptedException if the calling thread is interrupted while waiting
     * @throws AssertionError       if the shell does not exit within the default timeout
     */
    public static Result run(String stdin, Path tempDir) throws IOException, InterruptedException {
        Path bin = Files.createDirectories(tempDir.resolve("bin"));
        Path home = Files.createDirectories(tempDir.resolve("home"));
        Path work = Files.createDirectories(tempDir.resolve("work"));
        return run(stdin, work, bin, home);
    }

    /** Writes stdin off the caller thread so a full pipe cannot defeat the overall timeout. */
    private static void feed(OutputStream stream, String stdin) {
        Thread writer = new Thread(() -> {
            try (stream) {
                stream.write(stdin.getBytes(StandardCharsets.UTF_8));
            } catch (IOException ignored) {
                // the shell may exit before reading all input
            }
        });
        writer.setDaemon(true);
        writer.start();
    }

    private static CompletableFuture<String> drain(InputStream stream) {
        return CompletableFuture.supplyAsync(() -> {
            try (stream) {
                return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        });
    }
}
