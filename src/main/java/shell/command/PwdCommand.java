package shell.command;

import java.util.List;
import shell.Io;
import shell.ShellState;

/**
 * The {@code pwd} shell builtin, which writes the shell's current working directory ({@link ShellState#currentDir()})
 * followed by a newline ({@code '\n'}) to {@link Io#out()}.
 *
 * <p>Any extra arguments are ignored, session state is left unchanged, and nothing is written to {@link Io#err()}.
 *
 * <p>Instances are stateless and thread-safe.
 */
public final class PwdCommand implements Command {

    /** Creates a new {@code pwd} builtin command. */
    public PwdCommand() {}

    /**
     * Writes {@code state.currentDir()} followed by {@code '\n'} to {@code io.out()}, ignoring {@code args}.
     *
     * @param args the command words (ignored)
     * @param state the current shell state whose {@link ShellState#currentDir()} is printed; must not be {@code null}
     * @param io the streams for this invocation; {@code io} and {@code io.out()} must not be {@code null}, and nothing
     *     is written to {@code io.err()}
     * @throws NullPointerException if {@code state}, {@code io}, or {@code io.out()} is {@code null}
     */
    @Override
    public void run(List<String> args, ShellState state, Io io) {
        io.out().print(state.currentDir() + "\n");
    }
}
