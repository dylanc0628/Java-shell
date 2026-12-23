package shell.command;

import java.util.List;
import shell.Io;
import shell.ShellState;

/**
 * The {@code echo} shell builtin, which writes its arguments separated by single spaces followed by a newline
 * ({@code '\n'}) to {@link Io#out()}.
 *
 * <p>When invoked with no arguments beyond the command name (or an empty argument list), it writes only {@code '\n'}.
 * Empty-string arguments are preserved as positional words, producing adjacent spaces in the output (for example,
 * {@code [echo, a, "", b]} writes {@code "a  b\n"}). Session state is left unchanged and nothing is written to
 * {@link Io#err()}.
 *
 * <p>Instances are stateless and thread-safe.
 */
public final class EchoCommand implements Command {

    /** Creates a new {@code echo} builtin command. */
    public EchoCommand() {}

    /**
     * Writes {@code args.subList(1, args.size())} joined by {@code " "} plus {@code '\n'} to {@code io.out()}.
     *
     * @param args the command words, where {@code args.get(0)} is the command name and remaining elements are the
     *     strings to print; must not be {@code null}
     * @param state the current shell state (unused and left unmodified)
     * @param io the streams for this invocation; {@code io} and {@code io.out()} must not be {@code null}, and nothing
     *     is written to {@code io.err()}
     * @throws NullPointerException if {@code args}, {@code io}, or {@code io.out()} is {@code null}
     */
    @Override
    public void run(List<String> args, ShellState state, Io io) {
        String text = args.size() > 1 ? String.join(" ", args.subList(1, args.size())) : "";
        io.out().print(text + "\n");
    }
}
