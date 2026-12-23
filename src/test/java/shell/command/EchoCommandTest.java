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

/** Unit tests for {@link EchoCommand}. */
class EchoCommandTest {

    @Test
    void run_multipleArguments_writesSpaceJoinedArgumentsWithNewlineAndEmptyStderr() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new EchoCommand();
            ShellState state = new ShellState(Path.of("/work"), Map.of());

            command.run(List.of("echo", "hello", "world"), state, new Io(in, out, err));

            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("hello world\n");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_noArguments_writesOnlyNewlineAndEmptyStderr() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new EchoCommand();
            ShellState state = new ShellState(Path.of("/work"), Map.of());

            command.run(List.of("echo"), state, new Io(in, out, err));

            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("\n");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_emptyStringMiddleArgument_preservesAdjacentSpacesAndWritesEmptyStderr() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new EchoCommand();
            ShellState state = new ShellState(Path.of("/work"), Map.of());

            command.run(List.of("echo", "a", "", "b"), state, new Io(in, out, err));

            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("a  b\n");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }
}
