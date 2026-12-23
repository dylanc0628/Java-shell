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

/** Unit tests for {@link PwdCommand}. */
class PwdCommandTest {

    @Test
    void run_noExtraArguments_writesCurrentDirWithNewlineAndEmptyStderr() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new PwdCommand();
            ShellState state = new ShellState(Path.of("/workspace/project"), Map.of());

            command.run(List.of("pwd"), state, new Io(in, out, err));

            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("/workspace/project\n");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_extraArguments_ignoresArgumentsAndWritesCurrentDirWithEmptyStderr() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new PwdCommand();
            ShellState state = new ShellState(Path.of("/workspace/project/sub"), Map.of());

            command.run(List.of("pwd", "extra", "ignored"), state, new Io(in, out, err));

            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("/workspace/project/sub\n");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }
}
