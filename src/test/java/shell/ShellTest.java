package shell;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import shell.command.Builtins;
import shell.exec.Executor;

/** Unit tests for {@link Shell}. */
class ShellTest {

    private static final Path WORK_DIR = Path.of("/work");

    @Test
    void run_echoThenExit_writesPromptsAndOutputAndReturnsZero() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream("echo a\nexit\n".getBytes(StandardCharsets.UTF_8));
                PrintStream out = new PrintStream(outBytes, false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            Shell shell =
                    new Shell(new ShellState(WORK_DIR, Map.of()), new Io(in, out, err), new Executor(new Builtins()));

            int status = shell.run();

            assertThat(status).isZero();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("$ a\n$ ");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_beforeEachRead_flushesPromptToOut() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        List<String> flushedBeforeRead = new ArrayList<>();
        List<byte[]> chunks =
                List.of("echo a\n".getBytes(StandardCharsets.UTF_8), "exit\n".getBytes(StandardCharsets.UTF_8));

        try (InputStream in = new ChunkedObservingInputStream(
                        chunks, () -> flushedBeforeRead.add(outBytes.toString(StandardCharsets.UTF_8)));
                PrintStream out =
                        new PrintStream(new BufferedOutputStream(outBytes, 8192), false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            Shell shell =
                    new Shell(new ShellState(WORK_DIR, Map.of()), new Io(in, out, err), new Executor(new Builtins()));

            int status = shell.run();

            assertThat(status).isZero();
            assertThat(flushedBeforeRead).containsExactly("$ ", "$ a\n$ ");
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("$ a\n$ ");
        }
    }

    @Test
    void run_linesAfterExit_doesNotExecuteSubsequentLines() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream("exit\necho should-not-run\n".getBytes(StandardCharsets.UTF_8));
                PrintStream out = new PrintStream(outBytes, false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            Shell shell =
                    new Shell(new ShellState(WORK_DIR, Map.of()), new Io(in, out, err), new Executor(new Builtins()));

            int status = shell.run();

            assertThat(status).isZero();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("$ ");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_utf8Input_decodesNonAsciiCharacters() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        byte[] utf8Input = "echo café 日本語\nexit\n".getBytes(StandardCharsets.UTF_8);
        try (InputStream in = new ByteArrayInputStream(utf8Input);
                PrintStream out = new PrintStream(outBytes, false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            Shell shell =
                    new Shell(new ShellState(WORK_DIR, Map.of()), new Io(in, out, err), new Executor(new Builtins()));

            int status = shell.run();

            assertThat(status).isZero();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("$ café 日本語\n$ ");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_emptyLine_printsNothingAndReprompts() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream("\necho a\nexit\n".getBytes(StandardCharsets.UTF_8));
                PrintStream out = new PrintStream(outBytes, false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            Shell shell =
                    new Shell(new ShellState(WORK_DIR, Map.of()), new Io(in, out, err), new Executor(new Builtins()));

            int status = shell.run();

            assertThat(status).isZero();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("$ $ a\n$ ");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_whitespaceOnlyLine_printsNothingAndReprompts() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream("   \t \necho a\nexit\n".getBytes(StandardCharsets.UTF_8));
                PrintStream out = new PrintStream(outBytes, false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            Shell shell =
                    new Shell(new ShellState(WORK_DIR, Map.of()), new Io(in, out, err), new Executor(new Builtins()));

            int status = shell.run();

            assertThat(status).isZero();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("$ $ a\n$ ");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_quotedEmptyCommand_reachesExecutorAndReportsNotFound() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream("''\nexit\n".getBytes(StandardCharsets.UTF_8));
                PrintStream out = new PrintStream(outBytes, false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            Shell shell =
                    new Shell(new ShellState(WORK_DIR, Map.of()), new Io(in, out, err), new Executor(new Builtins()));

            int status = shell.run();

            assertThat(status).isZero();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("$ : command not found\n$ ");
            assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void run_eofWithoutExit_propagatesNoSuchElementException() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            Shell shell =
                    new Shell(new ShellState(WORK_DIR, Map.of()), new Io(in, out, err), new Executor(new Builtins()));

            assertThatThrownBy(shell::run).isInstanceOf(NoSuchElementException.class);
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo("$ ");
        }
    }

    @Test
    void run_whenExitAlreadyRequested_writesNothingAndReturnsZero() throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream("echo skipped\n".getBytes(StandardCharsets.UTF_8));
                PrintStream out = new PrintStream(outBytes, false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, false, StandardCharsets.UTF_8)) {
            ShellState state = new ShellState(WORK_DIR, Map.of());
            state.requestExit();
            Shell shell = new Shell(state, new Io(in, out, err), new Executor(new Builtins()));

            int status = shell.run();

            assertThat(status).isZero();
            assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        }
    }

    @Test
    void constructor_nullCollaborator_throwsNullPointerException() throws IOException {
        ShellState state = new ShellState(WORK_DIR, Map.of());
        Executor executor = new Executor(new Builtins());
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(new ByteArrayOutputStream(), false, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(new ByteArrayOutputStream(), false, StandardCharsets.UTF_8)) {
            Io io = new Io(in, out, err);

            assertThatThrownBy(() -> new Shell(null, io, executor)).isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> new Shell(state, null, executor)).isInstanceOf(NullPointerException.class);
            assertThatThrownBy(() -> new Shell(state, io, null)).isInstanceOf(NullPointerException.class);
        }
    }

    /** Delivers one byte chunk per read call and invokes a callback immediately before each read. */
    private static final class ChunkedObservingInputStream extends InputStream {

        private final List<byte[]> chunks;
        private final Runnable beforeRead;
        private int chunkIndex;
        private int offset;

        private ChunkedObservingInputStream(List<byte[]> chunks, Runnable beforeRead) {
            this.chunks = chunks;
            this.beforeRead = beforeRead;
        }

        @Override
        public int read() {
            byte[] single = new byte[1];
            int count = read(single, 0, 1);
            return count == -1 ? -1 : single[0] & 0xFF;
        }

        @Override
        public int read(byte[] b, int off, int len) {
            if (len == 0) {
                return 0;
            }
            if (chunkIndex >= chunks.size()) {
                return -1;
            }
            if (offset == 0) {
                beforeRead.run();
            }
            byte[] chunk = chunks.get(chunkIndex);
            int remaining = chunk.length - offset;
            int toCopy = Math.min(len, remaining);
            System.arraycopy(chunk, offset, b, off, toCopy);
            offset += toCopy;
            if (offset == chunk.length) {
                chunkIndex++;
                offset = 0;
            }
            return toCopy;
        }
    }
}
