package shell.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import shell.Io;
import shell.ShellState;

/** Unit tests for {@link TypeCommand}. */
class TypeCommandTest {

    @TempDir
    Path tempDir;

    @Test
    void run_eachNameInBuiltinNames_printsShellBuiltinToOutAndEmptyErr() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());

        for (String name : Builtins.BUILTIN_NAMES) {
            runType(List.of("type", name), state, name + " is a shell builtin\n", "");
        }
    }

    @Test
    void run_executableOnStatePath_printsAbsolutePathToOutAndEmptyErr(@TempDir Path binDir) throws IOException {
        Path hello = binDir.resolve("hello");
        Files.writeString(hello, "#!/bin/sh\necho hi\n");
        assertThat(hello.toFile().setExecutable(true)).isTrue();
        ShellState state = new ShellState(tempDir, Map.of("PATH", binDir.toString()));

        runType(List.of("type", "hello"), state, "hello is " + hello + "\n", "");
    }

    @Test
    void run_unknownName_printsNotFoundToOutAndEmptyErr() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of("PATH", tempDir.toString()));

        runType(List.of("type", "nosuch"), state, "nosuch: not found\n", "");
    }

    @Test
    void run_unsetStatePath_doesNotUseProcessPathAndPrintsNotFound() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());

        runType(List.of("type", "sh"), state, "sh: not found\n", "");
    }

    @Test
    void run_extraArguments_ignoresArgumentsAfterFirst() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());

        runType(List.of("type", "echo", "extra"), state, "echo is a shell builtin\n", "");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    void run_noArgument_throwsIndexOutOfBoundsException() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new TypeCommand();

            assertThatThrownBy(() -> command.run(List.of("type"), state, new Io(in, out, err)))
                    .isInstanceOf(IndexOutOfBoundsException.class);
        }
        assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
    }

    private void runType(List<String> args, ShellState state, String expectedOut, String expectedErr)
            throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new TypeCommand();
            command.run(args, state, new Io(in, out, err));
        }
        assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo(expectedOut);
        assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEqualTo(expectedErr);
    }
}
