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
 * Characterization tests for running external commands, observed through a child JVM started by
 * {@link ShellProcess}.
 *
 * <p>The expectations pin the current behavior, not a specification. Pinned: quoted arguments reach the child as one
 * argument each; the child runs in the shell's current directory (canonical path after {@code cd}); child stdout and
 * stderr are passed through, with the prompt printed between them; the shell's environment is inherited; a non-zero
 * exit code is ignored and the shell continues; an unknown command reports {@code not found} on stdout; a child that
 * cannot be executed (bad interpreter) reports {@code failed to execute} on stdout and the shell continues.
 *
 * <p>Not pinned: the child's stdin behavior. The child shares the shell's stdin with the {@code Scanner} read-ahead
 * buffer, so what the child reads, and what the shell reads afterwards, is not deterministic.
 */
class ExternalCommandIT {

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

    private Map<String, String> env() {
        return Map.of("PATH", bin.toString());
    }

    @Test
    @Timeout(60)
    void external_quotedArgument_isPassedAsOneArgument() throws IOException {
        script("hello", "echo \"$#\"\nfor a in \"$@\"; do echo \"[$a]\"; done");

        Result result = ShellProcess.run(cwd, env(), "hello 'a b' c\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ 2\n[a b]\n[c]\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void external_afterCd_runsInCanonicalSubdirectory() throws IOException {
        Files.createDirectory(cwd.resolve("sub"));
        script("where", "pwd");
        Path expected = cwd.resolve("sub").toRealPath();

        Result result = ShellProcess.run(cwd, env(), "cd sub\nwhere\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + expected + "\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void external_childOutput_appearsOnShellStdoutAndStderrBetweenPrompts() throws IOException {
        script("talk", "echo out\necho err >&2");

        Result result = ShellProcess.run(cwd, env(), "talk\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ out\n$ ");
        assertThat(result.stderr()).isEqualTo("err\n");
    }

    @Test
    @Timeout(60)
    void external_environment_isInheritedByChild() throws IOException {
        script("showenv", "echo \"$MY_VAR\"");

        Result result =
                ShellProcess.run(cwd, Map.of("PATH", bin.toString(), "MY_VAR", "from-harness"), "showenv\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ from-harness\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void external_nonZeroExitCode_isIgnoredAndShellContinues() throws IOException {
        script("fail", "exit 7");
        script("after", "echo after");

        Result result = ShellProcess.run(cwd, env(), "fail\nafter\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ after\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void external_unknownCommand_reportsNotFoundOnStdout() {
        Result result = ShellProcess.run(cwd, env(), "nosuch\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ nosuch: command not found\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void external_badInterpreter_reportsFailedToExecuteOnStdoutAndContinues() throws IOException {
        Path broken = bin.resolve("broken");
        Files.writeString(broken, "#!/nonexistent/interp\n");
        assertThat(broken.toFile().setExecutable(true)).isTrue();

        Result result = ShellProcess.run(cwd, env(), "broken\necho still here\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ broken: failed to execute\n$ still here\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }
}
