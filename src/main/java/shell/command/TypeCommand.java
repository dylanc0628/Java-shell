package shell.command;

import java.util.List;
import shell.Io;
import shell.PathResolver;
import shell.ShellState;

/**
 * The {@code type} shell builtin, which reports whether its first argument is a shell builtin, an executable on
 * {@code PATH}, or not found.
 *
 * <p>Builtin membership is checked against {@link Builtins#BUILTIN_NAMES} with no separate list. External commands are
 * looked up via {@link PathResolver} using {@code PATH} from {@link ShellState#env(String)}, leaving an unset or empty
 * {@code PATH} unable to match anything. Any extra arguments after the first are ignored, session state is left
 * unchanged, and all output (including {@code "<name>: not found"}) is written to {@link Io#out()} with nothing
 * written to {@link Io#err()} (unchanged until M4-03).
 *
 * <p>Invoking {@code type} with no argument throws {@link IndexOutOfBoundsException} to preserve existing behavior
 * until M4-04.
 *
 * <p>Instances are stateless and thread-safe.
 */
public final class TypeCommand implements Command {

    /** Creates a new {@code type} builtin command. */
    public TypeCommand() {}

    /**
     * Identifies {@code args.get(1)} and writes a single {@code '\n'}-terminated line to {@code io.out()}:
     *
     * <ul>
     *   <li>{@code "<name> is a shell builtin"} if {@code name} is in {@link Builtins#BUILTIN_NAMES}
     *   <li>{@code "<name> is <absolute path>"} if {@link PathResolver} finds it on {@code state.env("PATH")}
     *   <li>{@code "<name>: not found"} otherwise
     * </ul>
     *
     * @param args the command words, where {@code args.get(1)} is the name to describe; must not be {@code null} and
     *     must contain at least two elements
     * @param state the shell session state supplying {@code env("PATH")}; must not be {@code null} when {@code name}
     *     is not a builtin
     * @param io the streams for this invocation; {@code io} and {@code io.out()} must not be {@code null}, and nothing
     *     is written to {@code io.err()}
     * @throws IndexOutOfBoundsException if {@code args} has fewer than two elements
     * @throws NullPointerException if {@code args}, {@code args.get(1)}, {@code io}, or {@code io.out()} is
     *     {@code null}, or if {@code args.get(1)} is not a builtin and {@code state} is {@code null}
     */
    @Override
    public void run(List<String> args, ShellState state, Io io) {
        String name = args.get(1);
        if (Builtins.BUILTIN_NAMES.contains(name)) {
            io.out().print(name + " is a shell builtin\n");
        } else {
            io.out()
                    .print(name
                            + new PathResolver(state.env("PATH").orElse(null))
                                    .find(name)
                                    .map(path -> " is " + path)
                                    .orElse(": not found")
                            + "\n");
        }
    }
}
