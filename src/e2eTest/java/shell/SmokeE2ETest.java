package shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Duration;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.support.InstalledShell;

class SmokeE2ETest {

    /** Variables a POSIX {@code sh} may add on its own when it starts {@code env}; not set by the launcher. */
    private static final Set<String> SH_INJECTED = Set.of("PWD", "OLDPWD", "SHLVL", "_");

    @TempDir
    Path tempDir;

    @Test
    @Timeout(60)
    void startScript_echoThenExit_printsEchoedTextAndExitsZero() throws Exception {
        InstalledShell.Result result = InstalledShell.run("echo hi\nexit\n", tempDir);

        assertThat(result.stdout()).isEqualTo("$ hi\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void launcher_childEnvironment_containsOnlyJavaHomePathAndHome() throws Exception {
        InstalledShell.Result result = InstalledShell.run("env\nexit\n", tempDir);

        String envOutput = result.stdout().substring("$ ".length());
        Set<String> names = new TreeSet<>();
        Arrays.stream(envOutput.split("\n"))
                .filter(line -> line.contains("="))
                .map(line -> line.substring(0, line.indexOf('=')))
                .filter(name -> !SH_INJECTED.contains(name))
                .forEach(names::add);

        assertThat(names).containsExactlyInAnyOrder("JAVA_HOME", "PATH", "HOME");
    }

    @Test
    @Timeout(60)
    void launcher_shellThatNeverExits_failsWithClearMessageWithinBoundedTime() throws Exception {
        Path bin = Files.createDirectories(tempDir.resolve("bin"));
        Path home = Files.createDirectories(tempDir.resolve("home"));
        Path work = Files.createDirectories(tempDir.resolve("work"));
        writeExecutable(bin.resolve("hang"), "#!/bin/sh\nexec sleep 5\n");

        long start = System.nanoTime();
        assertThatThrownBy(() -> InstalledShell.run("hang\nexit\n", work, bin, home, Duration.ofSeconds(2)))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("did not exit within");
        Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

        assertThat(elapsed).isLessThan(Duration.ofSeconds(15));
    }

    @Test
    @Timeout(60)
    void launcher_largeStdinToShellThatNeverReads_failsWithinBoundedTime() throws Exception {
        Path bin = Files.createDirectories(tempDir.resolve("bin"));
        Path home = Files.createDirectories(tempDir.resolve("home"));
        Path work = Files.createDirectories(tempDir.resolve("work"));
        writeExecutable(bin.resolve("hang"), "#!/bin/sh\nexec sleep 5\n");
        String payload = "hang\n" + "x".repeat(4 * 1024 * 1024) + "\n";

        long start = System.nanoTime();
        assertThatThrownBy(() -> InstalledShell.run(payload, work, bin, home, Duration.ofSeconds(2)))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("did not exit within");
        Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

        assertThat(elapsed).isLessThan(Duration.ofSeconds(15));
    }

    private static void writeExecutable(Path file, String content) throws IOException {
        Files.writeString(file, content, StandardCharsets.UTF_8);
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rwxr-xr-x"));
    }
}
