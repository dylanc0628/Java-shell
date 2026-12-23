package shell.exec;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import shell.Io;
import shell.PathResolver;
import shell.ShellState;
import shell.command.Builtins;
import shell.command.Command;
import shell.parse.Pipeline;

/**
 * Executes parsed command pipelines against a {@link ShellState} and {@link Io}.
 *
 * <p>Builtin commands are looked up in {@link Builtins} and invoked in-process with the full argument list and given
 * {@link Io}. Non-builtin commands are resolved once through {@link PathResolver} using {@code state.env("PATH")}; if
 * found, the resolved absolute path string is executed directly as {@code argv[0]} with {@code args[1..]} unchanged,
 * in {@link ShellState#currentDir()}, with the child environment replaced by {@link ShellState#env()} and inherited
 * standard I/O. There is no second {@code PATH} search and no fallthrough to later directories on start failure.
 */
public final class Executor {

    private final Builtins builtins;

    /**
     * Creates an executor that dispatches builtin commands through {@code builtins}.
     *
     * @param builtins registry of builtin commands; must not be {@code null}
     */
    public Executor(Builtins builtins) {
        this.builtins = builtins;
    }

    /**
     * Executes the first command in {@code pipeline} using {@code state} and {@code io}.
     *
     * <p>For an external command, this method blocks until the child process exits. If the calling thread is
     * interrupted while waiting, this method returns with the interrupt flag restored without destroying the child
     * process. Lookup and start failures are written to {@code io.out()}.
     *
     * @param pipeline parsed command pipeline to execute; must contain at least one command whose {@code args} list is
     *     non-empty
     * @param state mutable shell session state supplying the working directory, environment, and {@code PATH}
     * @param io input, output, and error streams passed to builtins and used for lookup and start-failure messages
     * @throws IndexOutOfBoundsException if the command's {@code args} list is empty
     */
    public void execute(Pipeline pipeline, ShellState state, Io io) {
        List<String> args = pipeline.commands().getFirst().args();
        String commandName = args.get(0);
        Optional<Command> builtin = builtins.lookup(commandName);
        if (builtin.isPresent()) {
            builtin.get().run(args, state, io);
            return;
        }
        new PathResolver(state.env("PATH").orElse(null))
                .find(commandName)
                .ifPresentOrElse(
                        resolved -> runExternal(resolved, args, state, io),
                        () -> io.out().println(commandName + ": command not found"));
    }

    private static void runExternal(Path resolved, List<String> args, ShellState state, Io io) {
        List<String> commandLine = new ArrayList<>(args.size());
        commandLine.add(resolved.toString());
        commandLine.addAll(args.subList(1, args.size()));
        try {
            ProcessBuilder pb = new ProcessBuilder(commandLine);
            pb.directory(state.currentDir().toFile());
            Map<String, String> childEnv = pb.environment();
            childEnv.clear();
            childEnv.putAll(state.env());
            pb.inheritIO();
            pb.start().waitFor();
        } catch (IOException e) {
            io.out().println(args.get(0) + ": failed to execute");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
