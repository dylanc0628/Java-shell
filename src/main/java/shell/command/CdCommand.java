package shell.command;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import shell.Io;
import shell.ShellState;

/**
 * The {@code cd} shell builtin, which changes {@link ShellState#currentDir()} to the canonicalized target directory.
 *
 * <p>Relative paths (including {@code ..} and {@code ~name}) are resolved against {@link ShellState#currentDir()}.
 * A literal {@code "~"} expands to {@code HOME} from {@link ShellState#env(String)}, and a {@code "~/"} prefix expands
 * to that {@code HOME} value followed by the remainder of the argument. The input list {@code args} is not mutated.
 *
 * <p>When {@code HOME} is absent, {@code "~"} passes {@code null} to {@link Path#resolve(String)} (throwing {@link
 * NullPointerException}) and {@code "~/..."} expands to {@code "null/..."} to preserve existing behavior until M4-05.
 * Error messages are written to {@link Io#out()} (unchanged until M4-03).
 *
 * <p>Instances are stateless and thread-safe.
 */
public final class CdCommand implements Command {

    /** Creates a new {@code cd} builtin command. */
    public CdCommand() {}

    /**
     * Resolves {@code args.get(1)} (after {@code ~} / {@code ~/} expansion) and updates {@link ShellState#currentDir()}
     * to {@link Path#toRealPath(java.nio.file.LinkOption...) its canonical path} if it names a directory.
     *
     * <p>If the expanded target does not exist, is not a directory, or is not a valid path string
     * ({@link InvalidPathException}), prints {@code "cd: <expanded>: No such file or directory\n"} to {@code io.out()}
     * and leaves {@link ShellState#currentDir()} unchanged. If resolving the canonical path throws {@link IOException},
     * prints {@code "<expanded> failed to execute\n"} to {@code io.out()} and leaves {@link ShellState#currentDir()}
     * unchanged. On success, nothing is written to {@code io.out()} or {@code io.err()}.
     *
     * @param args the command words, where {@code args.get(1)} is the target path argument; must not be {@code null}
     *     and must contain at least two elements, and is not mutated
     * @param state the shell session state supplying {@code currentDir()} and {@code env("HOME")} and receiving the
     *     updated directory; must not be {@code null}
     * @param io the streams for this invocation; {@code io} and {@code io.out()} must not be {@code null} when an
     *     error message is written
     * @throws IndexOutOfBoundsException if {@code args} has fewer than two elements
     * @throws NullPointerException if {@code args}, {@code args.get(1)}, {@code state}, or {@code state.currentDir()}
     *     is {@code null}, if {@code args.get(1)} is {@code "~"} and {@code HOME} is absent from {@code state}, or if
     *     an error message must be written and {@code io} or {@code io.out()} is {@code null}
     */
    @Override
    public void run(List<String> args, ShellState state, Io io) {
        String target = args.get(1);
        if (target.equals("~")) {
            target = state.env("HOME").orElse(null);
        } else if (target.startsWith("~/")) {
            target = state.env("HOME").orElse(null) + target.substring(1);
        }
        try {
            Path resolved = state.currentDir().resolve(target);
            if (Files.isDirectory(resolved)) {
                state.changeDir(resolved.toRealPath());
                return;
            }
        } catch (InvalidPathException e) {
            // Invalid path strings report missing directory, matching prior java.io.File behavior.
        } catch (IOException e) {
            io.out().print(target + " failed to execute\n");
            return;
        }
        io.out().print("cd: " + target + ": No such file or directory\n");
    }
}
