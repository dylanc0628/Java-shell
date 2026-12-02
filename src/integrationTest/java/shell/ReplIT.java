package shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.support.ShellProcess;
import shell.support.ShellProcess.Result;

/**
 * Characterization tests for the REPL loop, run through {@link ShellProcess} as a child JVM.
 *
 * <p>The expectations pin the current behavior, not a specification. Tests tagged {@code suspected-bug} pin crashes
 * that M4 is scheduled to fix; they assert the exception class name and exit code 1, not line numbers.
 */
class ReplIT {

    private static final Map<String, String> BASIC_ENV = Map.of("PATH", "/bin:/usr/bin");

    @TempDir
    Path cwd;

    @Test
    @Timeout(60)
    void repl_exitOnly_printsSinglePromptWithoutNewline() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "exit\n");

        assertThat(result.stdout()).isEqualTo("$ ");
    }

    @Test
    @Timeout(60)
    void repl_twoEchoes_printsPromptBeforeEachLine() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "echo a\necho b\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ a\n$ b\n$ ");
    }

    @Test
    @Timeout(60)
    void repl_exit_endsWithCodeZeroAndEmptyStderr() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "exit\n");

        assertThat(result.exitCode()).isZero();
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void repl_linesAfterExit_doNotRun() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "exit\necho no\n");

        assertThat(result.stdout()).isEqualTo("$ ");
    }

    @Test
    @Timeout(60)
    void repl_exitWithArgument_stillExitsWithZero() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "exit 3\n");

        assertThat(result.exitCode()).isZero();
        assertThat(result.stdout()).isEqualTo("$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void repl_emptyLine_crashesWithIndexOutOfBounds() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "\n");

        assertThat(result.stderr()).contains("IndexOutOfBoundsException");
        assertThat(result.exitCode()).isEqualTo(1);
        assertThat(result.stdout()).isEqualTo("$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void repl_whitespaceOnlyLine_crashesWithIndexOutOfBounds() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "   \t \n");

        assertThat(result.stderr()).contains("IndexOutOfBoundsException");
        assertThat(result.exitCode()).isEqualTo(1);
        assertThat(result.stdout()).isEqualTo("$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void repl_eofWithoutExit_crashesWithNoSuchElement() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "echo hi\n");

        assertThat(result.stdout()).isEqualTo("$ hi\n$ ");
        assertThat(result.stderr()).contains("NoSuchElementException");
        assertThat(result.exitCode()).isEqualTo(1);
    }

    // characterization: suspected bug (the crash half)
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void repl_lastLineWithoutNewline_runsBeforeEofCrash() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "echo hi");

        assertThat(result.stdout()).isEqualTo("$ hi\n$ ");
        assertThat(result.stderr()).contains("NoSuchElementException");
        assertThat(result.exitCode()).isEqualTo(1);
    }

    @Test
    @Timeout(60)
    void harness_emptyPathAndNoHome_typeLsIsNotFound() throws Exception {
        Path emptyBin = Files.createDirectory(cwd.resolve("emptybin"));

        Result result = ShellProcess.run(cwd, Map.of("PATH", emptyBin.toString()), "type ls\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ ls: not found\n$ ");
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void harness_shellThatDoesNotExit_isKilledAndFailsAtTimeout() {
        long start = System.nanoTime();

        assertThatThrownBy(() -> ShellProcess.run(cwd, BASIC_ENV, "sleep 30\nexit\n", Duration.ofSeconds(3)))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("did not exit");

        assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofSeconds(25));
    }
}
