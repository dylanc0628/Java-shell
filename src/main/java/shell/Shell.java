package shell;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import shell.exec.Executor;
import shell.parse.Parser;
import shell.parse.Pipeline;
import shell.parse.Tokenizer;

/**
 * Interactive read-eval-print loop (REPL) for the shell.
 *
 * <p>Reads command lines from {@link Io#in()} using UTF-8, writes and flushes the {@code "$ "} prompt to
 * {@link Io#out()} before each read, parses each non-empty token list via {@link Tokenizer} and {@link Parser}, and
 * dispatches it through the given {@link Executor} until {@link ShellState#exitRequested()} becomes {@code true}.
 *
 * <p>Lines that tokenize to no words (empty or whitespace-only) are skipped without output and cause a re-prompt.
 * Lines that produce a single empty-string token (such as {@code ''}) are not skipped and are dispatched normally.
 * End-of-input currently propagates {@link java.util.NoSuchElementException}, matching the pinned baseline behavior.
 */
public final class Shell {

    private static final String PROMPT = "$ ";

    private final ShellState state;
    private final Io io;
    private final Executor executor;

    /**
     * Creates a shell REPL wired to the given session state, streams, and command executor.
     *
     * @param state mutable shell session state; must not be {@code null}
     * @param io input, output, and error streams for the session; must not be {@code null}
     * @param executor executor used to run each parsed pipeline; must not be {@code null}
     * @throws NullPointerException if {@code state}, {@code io}, or {@code executor} is {@code null}
     */
    public Shell(ShellState state, Io io, Executor executor) {
        this.state = Objects.requireNonNull(state, "state");
        this.io = Objects.requireNonNull(io, "io");
        this.executor = Objects.requireNonNull(executor, "executor");
    }

    /**
     * Runs the REPL until {@link ShellState#exitRequested()} is {@code true}.
     *
     * <p>The prompt {@code "$ "} is written and flushed to {@link Io#out()} before every line read. Input is decoded
     * with {@link StandardCharsets#UTF_8}. Lines for which {@link Tokenizer#tokenize(String)} returns an empty list
     * are ignored and trigger the next prompt; lines producing at least one token (including {@code ""}) are parsed
     * and executed. The underlying {@link Scanner} wrapping {@link Io#in()} is closed when this method returns or
     * throws.
     *
     * @return the shell exit status ({@code 0} when terminated via exit request)
     * @throws java.util.NoSuchElementException if {@link Io#in()} reaches EOF before exit is requested
     */
    public int run() {
        try (Scanner scanner = new Scanner(io.in(), StandardCharsets.UTF_8)) {
            while (!state.exitRequested()) {
                io.out().print(PROMPT);
                io.out().flush();

                List<String> words = Tokenizer.tokenize(scanner.nextLine());
                if (words.isEmpty()) {
                    continue;
                }
                Pipeline pipeline = Parser.parse(words);
                executor.execute(pipeline, state, io);
            }
        }
        return 0;
    }
}
