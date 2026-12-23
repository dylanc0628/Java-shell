package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.command.Builtins;
import shell.exec.Executor;

/**
 * Integration tests verifying in-process wiring of {@link Shell}, {@link Builtins}, {@link Executor},
 * {@link ShellState}, and {@link Io}.
 */
class ShellWiringIT {

    @TempDir
    Path workDir;

    @TempDir
    Path binDir;

    @TempDir
    Path outDir;

    private record RunResult(int status, String out, String err) {}

    private static Path script(Path dir, String name, String body) throws IOException {
        Path file = dir.resolve(name);
        Files.writeString(file, "#!/bin/sh\n" + body + "\n");
        assertThat(file.toFile().setExecutable(true)).isTrue();
        return file;
    }

    private static RunResult runShell(Path initialDir, Map<String, String> env, String stdin) throws IOException {
        ShellState state = new ShellState(initialDir, env);
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        int status;
        try (InputStream in = new ByteArrayInputStream(stdin.getBytes(StandardCharsets.UTF_8));
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Shell shell = new Shell(state, new Io(in, out, err), new Executor(new Builtins()));
            status = shell.run();
        }
        return new RunResult(
                status, outBytes.toString(StandardCharsets.UTF_8), errBytes.toString(StandardCharsets.UTF_8));
    }

    @Test
    @Timeout(30)
    void dispatchAndType_allBuiltinNames_reportBuiltinAndNeverRunPathHelper() throws IOException {
        assertThat(Builtins.BUILTIN_NAMES).isNotEmpty();

        for (String name : Builtins.BUILTIN_NAMES) {
            Path marker = outDir.resolve("decoy-" + name + ".marker");
            script(binDir, name, ": > '" + marker + "'");

            String invocation = switch (name) {
                case "cd" -> "cd .";
                case "type" -> "type " + name;
                case "echo" -> "echo ok";
                default -> name;
            };
            String commands =
                    "exit".equals(name) ? "type exit\nexit\n" : "type " + name + "\n" + invocation + "\nexit\n";

            RunResult result = runShell(workDir, Map.of("PATH", binDir.toString()), commands);

            assertThat(result.status()).as("exit status for builtin %s", name).isEqualTo(0);
            assertThat(result.out())
                    .as("type output for builtin %s", name)
                    .startsWith("$ " + name + " is a shell builtin\n");
            assertThat(result.err()).as("stderr for builtin %s", name).isEmpty();
            assertThat(marker).as("decoy helper marker for builtin %s", name).doesNotExist();
        }
    }

    @Test
    @Timeout(30)
    void cdThenPwdAndExternal_updatesWorkingDirectoryForBuiltinsAndExternalProcesses() throws IOException {
        Path sub = Files.createDirectory(workDir.resolve("sub"));
        Path canonicalSub = sub.toRealPath();
        Path cwdFile = outDir.resolve("external-cwd.txt");
        script(binDir, "record_cwd", "pwd > '" + cwdFile + "'");

        RunResult result = runShell(workDir, Map.of("PATH", binDir.toString()), "cd sub\npwd\nrecord_cwd\nexit\n");

        assertThat(result.status()).isEqualTo(0);
        assertThat(result.out()).isEqualTo("$ $ " + canonicalSub + "\n$ $ ");
        assertThat(result.err()).isEmpty();
        assertThat(cwdFile).exists();
        assertThat(Files.readString(cwdFile)).isEqualTo(canonicalSub + "\n");
    }

    @Test
    @Timeout(30)
    void typeAndExecution_withStatePath_agreeOnExactResolvedPath() throws IOException {
        Path firstBin = Files.createDirectory(binDir.resolve("first"));
        Path secondBin = Files.createDirectory(binDir.resolve("second"));
        Path invokedFile = outDir.resolve("invoked-path.txt");
        Path expectedHelper = script(firstBin, "helper", "printf '%s' \"$0\" > '" + invokedFile + "'");
        script(secondBin, "helper", "printf 'SHADOWED' > '" + invokedFile + "'");
        String pathEnv = firstBin + File.pathSeparator + secondBin;

        RunResult result = runShell(workDir, Map.of("PATH", pathEnv), "type helper\nhelper\nexit\n");

        assertThat(result.status()).isEqualTo(0);
        assertThat(result.err()).isEmpty();
        assertThat(result.out()).startsWith("$ helper is ").endsWith("\n$ $ ");
        String reportedPath =
                result.out().substring("$ helper is ".length(), result.out().indexOf('\n'));
        assertThat(reportedPath).isEqualTo(expectedHelper.toString());
        assertThat(invokedFile).exists();
        assertThat(Files.readString(invokedFile)).isEqualTo(reportedPath);
    }

    @Test
    @Timeout(30)
    void exit_endsShellRunWithZeroAndStopsBeforeSubsequentCommands() throws IOException {
        Path afterExitMarker = outDir.resolve("after-exit.marker");
        script(binDir, "should_not_run", ": > '" + afterExitMarker + "'");

        RunResult result =
                runShell(workDir, Map.of("PATH", binDir.toString()), "echo before\nexit\necho after\nshould_not_run\n");

        assertThat(result.status()).isEqualTo(0);
        assertThat(result.out()).isEqualTo("$ before\n$ ");
        assertThat(result.err()).isEmpty();
        assertThat(afterExitMarker).doesNotExist();
    }
}
