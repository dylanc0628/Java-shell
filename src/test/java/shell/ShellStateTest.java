package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import shell.command.Command;

/** Unit tests for {@link ShellState}, {@link Io}, and {@link Command}. */
class ShellStateTest {

    @Test
    void currentDir_initialAndAfterChangeDir_returnsCurrentDirectory() {
        Path initialDir = Path.of("/initial");
        Path updatedDir = Path.of("/initial/sub");
        ShellState state = new ShellState(initialDir, Map.of());

        assertThat(state.currentDir()).isEqualTo(initialDir);

        state.changeDir(updatedDir);

        assertThat(state.currentDir()).isEqualTo(updatedDir);
    }

    @Test
    void env_presentAbsentAndCallerMapMutated_returnsCopiedMapValueOrEmpty() {
        Map<String, String> callerEnv = new HashMap<>();
        callerEnv.put("PATH", "/usr/bin:/bin");
        callerEnv.put("HOME", "/home/tester");
        ShellState state = new ShellState(Path.of("/work"), callerEnv);

        callerEnv.put("PATH", "/mutated");
        callerEnv.remove("HOME");
        callerEnv.put("ADDED", "later");

        Optional<String> path = state.env("PATH");
        assertThat(path).contains("/usr/bin:/bin");
        assertThat(state.env("HOME")).contains("/home/tester");
        assertThat(state.env("ABSENT")).isEmpty();
        assertThat(state.env("ADDED")).isEmpty();
    }

    @Test
    void exitRequested_initialAndAfterRequestExit_changesFromFalseToTrue() {
        ShellState state = new ShellState(Path.of("/work"), Map.of());

        assertThat(state.exitRequested()).isFalse();

        state.requestExit();

        assertThat(state.exitRequested()).isTrue();
    }

    @Test
    void command_runWithIoAndState_passesArgsStreamsAndState() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Io io = new Io(in, out, err);
            ShellState state = new ShellState(Path.of("/work"), Map.of());
            Command command = (List<String> args, ShellState currentState, Io streams) -> {
                streams.out().println(args.get(0));
                streams.err().println("err");
                currentState.requestExit();
            };

            command.run(List.of("exit"), state, io);

            assertThat(io.in()).isSameAs(in);
            assertThat(io.out()).isSameAs(out);
            assertThat(io.err()).isSameAs(err);
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("exit" + System.lineSeparator());
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEqualTo("err" + System.lineSeparator());
            assertThat(state.exitRequested()).isTrue();
        }
    }
}
