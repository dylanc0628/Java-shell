package shell.command;

import java.util.List;
import shell.Io;
import shell.ShellState;

/**
 * Contract for an in-process shell builtin command.
 *
 * <p>Implementations read and update session state through {@link ShellState} and write output through {@link Io}
 * rather than accessing process-global streams or working directory state directly.
 */
@FunctionalInterface
public interface Command {

    /**
     * Executes this command for a single invocation.
     *
     * @param args the command words in order, where {@code args.get(0)} is the invoked command name and remaining
     *     elements are its arguments
     * @param state the mutable shell session state (working directory, environment, and exit flag)
     * @param io the input, output, and error streams for this invocation
     */
    void run(List<String> args, ShellState state, Io io);
}
