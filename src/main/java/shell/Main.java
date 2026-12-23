package shell;

import java.nio.file.Path;
import shell.command.Builtins;
import shell.exec.Executor;

/**
 * Process entry point for the interactive shell.
 *
 * <p>Wires the standard streams, environment, and initial working directory into a {@link Shell} and maps its return
 * status to the process exit code.
 */
public final class Main {

    private Main() {}

    /**
     * Starts the shell using {@code System.in}, {@code System.out}, {@code System.err}, {@code System.getenv()}, and
     * the {@code user.dir} system property, then exits with a non-zero status returned by {@link Shell#run()}.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        ShellState state = new ShellState(Path.of(System.getProperty("user.dir")), System.getenv());
        Io io = new Io(System.in, System.out, System.err);
        Shell shell = new Shell(state, io, new Executor(new Builtins()));
        int status = shell.run();
        if (status != 0) {
            System.exit(status);
        }
    }
}
