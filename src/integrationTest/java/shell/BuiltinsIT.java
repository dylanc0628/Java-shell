package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.support.ShellProcess;
import shell.support.ShellProcess.Result;

/**
 * Characterization tests for the {@code echo}, {@code type} and {@code pwd} builtins, run through
 * {@link ShellProcess} as a child JVM.
 *
 * <p>The expectations pin the current behavior, not a specification. The test tagged {@code suspected-bug} pins a
 * crash (uncaught {@code IndexOutOfBoundsException}, exit code 1) that M4 is scheduled to fix; it asserts the
 * exception class name and exit code, not line numbers.
 */
class BuiltinsIT {

    private static final Map<String, String> BASIC_ENV = Map.of("PATH", "/bin:/usr/bin");

    @TempDir
    Path cwd;

    @Test
    @Timeout(60)
    void echo_noArguments_printsEmptyLine() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "echo\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ \n$ ");
    }

    @Test
    @Timeout(60)
    void echo_extraSpaces_collapsesToSingleSpaces() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "echo hello   world\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello world\n$ ");
    }

    @Test
    @Timeout(60)
    void echo_quotedArguments_keepInnerSpacesAndEscapedQuote() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "echo 'a  b' \"c\\\"d\"\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ a  b c\"d\n$ ");
    }

    @Test
    @Timeout(60)
    void echo_emptyQuotedArgument_isKeptAsEmptyArgument() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "echo a '' b\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ a  b\n$ ");
    }

    @Test
    @Timeout(60)
    void type_eachBuiltinName_reportsShellBuiltin() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "type echo\ntype exit\ntype type\ntype pwd\ntype cd\nexit\n");

        assertThat(result.stdout())
                .isEqualTo("$ echo is a shell builtin\n$ exit is a shell builtin\n$ type is a shell builtin\n"
                        + "$ pwd is a shell builtin\n$ cd is a shell builtin\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void type_executableOnPath_reportsAbsolutePath(@TempDir Path binDir) throws IOException {
        Path hello = binDir.resolve("hello");
        Files.writeString(hello, "#!/bin/sh\necho hi\n");
        assertThat(hello.toFile().setExecutable(true)).isTrue();

        Result result = ShellProcess.run(cwd, Map.of("PATH", binDir.toString()), "type hello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello is " + hello + "\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void type_unknownName_printsNotFoundOnStdout() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "type nosuch\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ nosuch: not found\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void type_extraArguments_onlyFirstArgumentCounts() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "type echo extra\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ echo is a shell builtin\n$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void type_noArgument_crashesWithIndexOutOfBounds() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "type\nexit\n");

        assertThat(result.stderr()).contains("IndexOutOfBoundsException");
        assertThat(result.exitCode()).isEqualTo(1);
        assertThat(result.stdout()).isEqualTo("$ ");
    }

    @Test
    @Timeout(60)
    void pwd_atStart_printsStartingDirectoryAsGiven() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "pwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ " + cwd + "\n$ ");
    }

    @Test
    @Timeout(60)
    void pwd_withArgument_ignoresArgument() {
        Result result = ShellProcess.run(cwd, BASIC_ENV, "pwd x\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ " + cwd + "\n$ ");
    }
}
