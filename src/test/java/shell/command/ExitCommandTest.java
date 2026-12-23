package shell.command;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import shell.Io;
import shell.ShellState;

/** Unit tests for {@link ExitCommand}. */
class ExitCommandTest {

    @Test
    void run_noArguments_requestsExitAndWritesNothingToStdoutOrStderr() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new ExitCommand();
            ShellState state = new ShellState(Path.of("/work"), Map.of());

            command.run(List.of("exit"), state, new Io(in, out, err));

            assertThat(state.exitRequested()).isTrue();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEmpty();
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_extraArguments_ignoresArgumentsRequestsExitAndWritesNothingToStdoutOrStderr() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new ExitCommand();
            ShellState state = new ShellState(Path.of("/work"), Map.of());

            command.run(List.of("exit", "0", "extra"), state, new Io(in, out, err));

            assertThat(state.exitRequested()).isTrue();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEmpty();
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }
}
