package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.support.ShellProcess;
import shell.support.ShellProcess.Result;

/**
 * Characterization tests for the {@link ShellProcess} harness itself, so that the other integration tests can rely on
 * it.
 *
 * <p>Pinned behaviors:
 * <ul>
 *   <li>The child sees exactly the {@code PATH}, {@code HOME} and working directory the test set. The working
 *       directory is compared by its real path. An absent {@code HOME} is seen as empty.</li>
 *   <li>Stdout and stderr are captured separately and completely when each stream carries 1 MiB, with no hang.</li>
 * </ul>
 *
 * <p>The tests use a {@code script} helper that writes a {@code #!/bin/sh} file into a {@code @TempDir} on a
 * temporary {@code PATH}. They never read the developer's real {@code HOME} or {@code PATH}.
 */
class HarnessIT {

    private static final int ONE_MIB = 1024 * 1024;

    @TempDir
    Path cwd;

    @TempDir
    Path bin;

    private Path script(String name, String body) throws IOException {
        Path file = bin.resolve(name);
        Files.writeString(file, "#!/bin/sh\n" + body + "\n");
        assertThat(file.toFile().setExecutable(true)).isTrue();
        return file;
    }

    @Test
    @Timeout(60)
    void harness_pathHomeAndCwd_areExactlyTheValuesTheTestSet() throws IOException {
        script("show", "echo \"PATH=[$PATH]\"\necho \"HOME=[$HOME]\"\necho \"PWD=[$(pwd -P)]\"");
        Path home = Files.createDirectory(cwd.resolve("fake-home"));
        Map<String, String> env = Map.of("PATH", bin.toString(), "HOME", home.toString());

        Result result = ShellProcess.run(cwd, env, "show\nexit\n");

        assertThat(result.stdout())
                .isEqualTo("$ PATH=[" + bin + "]\nHOME=[" + home + "]\nPWD=[" + cwd.toRealPath() + "]\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void harness_homeAbsent_isEmptyInChild() throws IOException {
        script("show", "echo \"HOME=[$HOME]\"");

        Result result = ShellProcess.run(cwd, Map.of("PATH", bin.toString()), "show\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ HOME=[]\n$ ");
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(120)
    void harness_oneMibOnEachStream_isCapturedSeparatelyAndCompletely() throws IOException {
        // 16384 lines of 64 bytes (63 letters + newline) = 1 MiB per stream.
        String line = "A".repeat(63);
        script(
                "flood",
                "i=0\nwhile [ $i -lt 16384 ]; do\n  echo " + line + "\n  echo " + line.replace('A', 'B')
                        + " >&2\n  i=$((i + 1))\ndone");

        Result result = ShellProcess.run(cwd, Map.of("PATH", bin.toString()), "flood\nexit\n");

        assertThat(result.stdout()).hasSize(ONE_MIB + 4);
        assertThat(result.stdout()).isEqualTo("$ " + (line + "\n").repeat(16384) + "$ ");
        assertThat(result.stderr()).hasSize(ONE_MIB);
        assertThat(result.stderr()).isEqualTo((line.replace('A', 'B') + "\n").repeat(16384));
        assertThat(result.exitCode()).isZero();
    }
}
