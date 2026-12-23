package shell.exec;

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
import shell.command.Builtins;
import shell.parse.Pipeline;
import shell.parse.SimpleCommand;

/** Unit tests for {@link Executor}. */
class ExecutorTest {

    @Test
    void execute_builtinCommand_runsBuiltinsCommandWithFullArgsAndGivenIo() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Executor executor = new Executor(new Builtins());
            Pipeline pipeline = new Pipeline(List.of(new SimpleCommand(List.of("echo", "hello", "world"), List.of())));
            ShellState state = new ShellState(Path.of("/work"), Map.of());

            executor.execute(pipeline, state, new Io(in, out, err));

            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("hello world\n");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }
}
