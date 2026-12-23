package shell.command;

import java.util.List;
import shell.Io;
import shell.ShellState;

/**
 * The {@code exit} shell builtin, which requests shell termination via {@link ShellState#requestExit()} without
 * terminating the JVM directly.
 *
 * <p>All arguments are ignored, and nothing is written to {@link Io#out()} or {@link Io#err()}.
 *
 * <p>Instances are stateless and thread-safe.
 */
public final class ExitCommand implements Command {

    /** Creates a new {@code exit} builtin command. */
    public ExitCommand() {}

    /**
     * Marks {@code state} for shell termination via {@link ShellState#requestExit()}, ignoring {@code args} and
     * writing nothing to {@code io}.
     *
     * @param args the command words (ignored)
     * @param state the mutable shell state on which {@link ShellState#requestExit()} is invoked; must not be
     *     {@code null}
     * @param io the streams for this invocation (unused; nothing is written to {@code io.out()} or {@code io.err()})
     * @throws NullPointerException if {@code state} is {@code null}
     */
    @Override
    public void run(List<String> args, ShellState state, Io io) {
        state.requestExit();
    }
}
