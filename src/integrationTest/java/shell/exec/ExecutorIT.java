package shell.exec;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.Io;
import shell.ShellState;
import shell.command.Builtins;
import shell.parse.Pipeline;
import shell.parse.SimpleCommand;

/** Integration tests for {@link Executor} running real external processes. */
class ExecutorIT {

    @TempDir
    Path workDir;

    @TempDir
    Path binDir;

    @TempDir
    Path outDir;

    private static Path script(Path dir, String name, String body) throws IOException {
        Path file = dir.resolve(name);
        Files.writeString(file, "#!/bin/sh\n" + body + "\n");
        assertThat(file.toFile().setExecutable(true)).isTrue();
        return file;
    }

    @Test
    @Timeout(30)
    void execute_externalCommandOnStatePath_runsWithExactArgsInStateCurrentDirAndWaits() throws IOException {
        Path outFile = outDir.resolve("recorded.txt");
        script(
                binDir,
                "record",
                "{\n  pwd\n  for arg in \"$@\"; do\n    printf '%s\\n' \"$arg\"\n  done\n} > '" + outFile + "'");
        ShellState state = new ShellState(workDir, Map.of("PATH", binDir.toString()));
        Pipeline pipeline = new Pipeline(List.of(new SimpleCommand(List.of("record", "a b", "", "c"), List.of())));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            new Executor(new Builtins()).execute(pipeline, state, new Io(in, out, err));
        }

        assertThat(outFile).exists();
        assertThat(Files.readString(outFile)).isEqualTo(workDir.toRealPath() + "\na b\n\nc\n");
        assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
    }

    @Test
    @Timeout(30)
    void execute_statePathOverridesJvmPath_runsTempHelperAndDoesNotFallbackToJvmPath() throws IOException {
        Path stateMarker = outDir.resolve("state-path.marker");
        Path jvmMarker = outDir.resolve("jvm-path.marker");
        script(binDir, "state_only_helper", ": > '" + stateMarker + "'");
        ShellState withTempPath = new ShellState(workDir, Map.of("PATH", binDir.toString()));
        ShellState withoutPath = new ShellState(workDir, Map.of());
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Executor executor = new Executor(new Builtins());
            Io io = new Io(in, out, err);
            executor.execute(
                    new Pipeline(List.of(new SimpleCommand(List.of("state_only_helper"), List.of()))),
                    withTempPath,
                    io);
            executor.execute(
                    new Pipeline(List.of(new SimpleCommand(List.of("sh", "-c", ": > '" + jvmMarker + "'"), List.of()))),
                    withoutPath,
                    io);
        }

        assertThat(stateMarker).exists();
        assertThat(jvmMarker).doesNotExist();
    }

    @Test
    @Timeout(30)
    void execute_childEnvironment_equalsStateEnvironment() throws IOException {
        String hostOnlyKey = System.getenv().keySet().stream()
                .filter(k -> k.matches("[A-Za-z][A-Za-z0-9_]*"))
                .filter(k -> !Set.of("PATH", "PWD", "SHLVL", "IFS", "OPTIND", "PPID", "PS1", "PS2", "PS4")
                        .contains(k))
                .findFirst()
                .orElseThrow(() -> new AssertionError("expected at least one host env var"));
        Path outFile = outDir.resolve("env.txt");
        script(
                binDir,
                "checkenv",
                "printf 'CUSTOM=%s\\nHOST=%s\\n' \"$CUSTOM_VAR\" \"${" + hostOnlyKey + "+PRESENT}\" > '" + outFile
                        + "'");
        ShellState state = new ShellState(workDir, Map.of("PATH", binDir.toString(), "CUSTOM_VAR", "from-state"));
        Pipeline pipeline = new Pipeline(List.of(new SimpleCommand(List.of("checkenv"), List.of())));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            new Executor(new Builtins()).execute(pipeline, state, new Io(in, out, err));
        }

        assertThat(outFile).exists();
        assertThat(Files.readString(outFile)).isEqualTo("CUSTOM=from-state\nHOST=\n");
    }

    @Test
    @Timeout(30)
    void execute_unknownCommand_printsCommandNotFoundOnOutAndEmptyErr() throws IOException {
        ShellState state = new ShellState(workDir, Map.of("PATH", binDir.toString()));
        Pipeline pipeline = new Pipeline(List.of(new SimpleCommand(List.of("nosuch"), List.of())));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            new Executor(new Builtins()).execute(pipeline, state, new Io(in, out, err));
        }

        assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("nosuch: command not found\n");
        assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
    }

    @Test
    @Timeout(30)
    void execute_badInterpreter_printsFailedToExecuteOnOutAndEmptyErr() throws IOException {
        Path broken = binDir.resolve("broken");
        Files.writeString(broken, "#!/nonexistent/interp\n");
        assertThat(broken.toFile().setExecutable(true)).isTrue();
        ShellState state = new ShellState(workDir, Map.of("PATH", binDir.toString()));
        Pipeline pipeline = new Pipeline(List.of(new SimpleCommand(List.of("broken"), List.of())));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            new Executor(new Builtins()).execute(pipeline, state, new Io(in, out, err));
        }

        assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("broken: failed to execute\n");
        assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
    }

    @Test
    @Timeout(30)
    void execute_callingThreadInterruptedWhileWaiting_returnsWithInterruptFlagSet() throws Exception {
        Path pidFile = outDir.resolve("waiter.pid");
        Path startedFile = outDir.resolve("waiter.started");
        script(binDir, "waiter", "printf '%s' \"$$\" > '" + pidFile + "'\n: > '" + startedFile + "'\nexec sleep 30");
        ShellState state = new ShellState(workDir, Map.of("PATH", binDir + ":/bin:/usr/bin"));
        Pipeline pipeline = new Pipeline(List.of(new SimpleCommand(List.of("waiter"), List.of())));
        AtomicBoolean interruptedAfterReturn = new AtomicBoolean(false);
        CountDownLatch finished = new CountDownLatch(1);

        Thread worker = new Thread(() -> {
            ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            try (InputStream in = new ByteArrayInputStream(new byte[0]);
                    PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                    PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
                new Executor(new Builtins()).execute(pipeline, state, new Io(in, out, err));
                interruptedAfterReturn.set(Thread.currentThread().isInterrupted());
            } catch (IOException e) {
                throw new AssertionError(e);
            } finally {
                finished.countDown();
            }
        });

        try {
            worker.start();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (!Files.exists(startedFile) && System.nanoTime() < deadline) {
                Thread.sleep(10);
            }
            assertThat(startedFile).exists();

            worker.interrupt();

            assertThat(finished.await(5, TimeUnit.SECONDS)).isTrue();
            worker.join(5_000);
            assertThat(worker.isAlive()).isFalse();
            assertThat(interruptedAfterReturn.get()).isTrue();
        } finally {
            if (Files.exists(pidFile)) {
                String pidText = Files.readString(pidFile).trim();
                if (!pidText.isEmpty()) {
                    ProcessHandle.of(Long.parseLong(pidText)).ifPresent(ProcessHandle::destroyForcibly);
                }
            }
        }
    }

    @Test
    @Timeout(30)
    void execute_externalCommand_passesResolvedAbsolutePathAsArgv0MatchingType() throws IOException {
        Path argvFile = outDir.resolve("argv.txt");
        script(binDir, "tool", "printf '%s\\n' \"$0\" \"$@\" > '" + argvFile + "'");
        ShellState state = new ShellState(workDir, Map.of("PATH", binDir.toString()));
        Executor executor = new Executor(new Builtins());
        ByteArrayOutputStream typeOutBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream typeOut = new PrintStream(typeOutBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Io io = new Io(in, typeOut, err);
            executor.execute(new Pipeline(List.of(new SimpleCommand(List.of("type", "tool"), List.of()))), state, io);
            executor.execute(
                    new Pipeline(List.of(new SimpleCommand(List.of("tool", "first", "second arg"), List.of()))),
                    state,
                    io);
        }

        String typeLine = typeOutBytes.toString(StandardCharsets.UTF_8);
        assertThat(typeLine).startsWith("tool is ").endsWith("\n");
        String resolvedPath = typeLine.substring("tool is ".length(), typeLine.length() - 1);
        assertThat(argvFile).exists();
        assertThat(Files.readString(argvFile)).isEqualTo(resolvedPath + "\nfirst\nsecond arg\n");
        assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
    }
}
