package shell.parse;

/**
 * Output redirection attached to a {@link SimpleCommand}.
 *
 * <p>No validation is performed on construction; {@code target} is resolved when the command is executed.
 *
 * @param fd the redirected file descriptor number (for example {@code 1} for stdout or {@code 2} for stderr)
 * @param target the redirection target path string as parsed
 * @param append {@code true} to append to the target file, {@code false} to truncate it
 */
public record Redirection(int fd, String target, boolean append) {}
