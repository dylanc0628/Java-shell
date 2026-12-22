package shell;

import java.io.File;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Finds executables in the directories of a {@code PATH} value.
 *
 * <p>Pinned contract (unit tests in {@code PathResolverTest}, integration tests in {@code PathLookupIT}); callers
 * such as {@code type} and command execution rely on it:
 *
 * <ul>
 *   <li>A {@code null} or empty {@code PATH} value finds nothing. The working directory is not searched.
 *   <li>Entries are split like {@code String.split}: empty entries inside the value are kept, trailing empty
 *       entries are dropped. An empty entry resolves against {@code /}.
 *   <li>A command name that contains {@code /} is joined to each entry like any other name. For example,
 *       {@code bin/sh} under {@code /usr} looks for {@code /usr/bin/sh}, and {@code /bin/sh} under {@code /usr/bin}
 *       looks for {@code /usr/bin/bin/sh}. The name is never used as given.
 *   <li>A relative entry resolves against the JVM's working directory at startup ({@code user.dir}), not against
 *       the shell's current directory, which {@code cd} changes.
 *   <li>The first regular file that is executable wins. Directories and non-executable files are skipped.
 *   <li>The result is absolute. It is not normalized or canonicalized: {@code .} and {@code ..} segments and
 *       symlinks are kept as written, so {@code type} prints them unchanged. Repeated and trailing separators are
 *       collapsed as {@link File} does ({@code dir//} gives {@code dir/tool}). Callers must not call
 *       {@code normalize()} or {@code toRealPath()} on the result.
 *   <li>A candidate whose path cannot be represented as a {@link Path} is skipped, and the search continues.
 * </ul>
 *
 * <p>Instances are immutable and safe to share between threads. Each lookup reads the file system, so it is not
 * constant-time: it costs up to two checks per entry, stopping at the first match.
 */
public final class PathResolver {

    private static final Pattern SEPARATOR = Pattern.compile(Pattern.quote(File.pathSeparator));

    private final String pathValue;

    /**
     * Creates a resolver over one {@code PATH} value. The value is stored as given and is not re-read from the
     * environment.
     *
     * @param pathValue the {@code PATH} value, entries separated by {@link File#pathSeparator}; {@code null} for an
     *     unset variable
     */
    public PathResolver(String pathValue) {
        this.pathValue = pathValue;
    }

    /**
     * Returns the absolute path of the first executable regular file named {@code command} in the {@code PATH}
     * directories, in order.
     *
     * <p>The search stops at the first match, so later entries are not checked.
     *
     * @param command the command name to look up; must be non-null. A name containing {@code /} is joined to each
     *     entry (see the class documentation)
     * @return the absolute path of the match, or empty when there is no match or the {@code PATH} value is
     *     {@code null} or empty
     * @throws NullPointerException if {@code command} is {@code null} and the {@code PATH} value is non-empty. The
     *     null and empty check on the {@code PATH} value runs first, so a {@code null} command with an unset or empty
     *     {@code PATH} returns empty
     */
    public Optional<Path> find(String command) {
        if (pathValue == null || pathValue.isEmpty()) {
            return Optional.empty();
        }
        return SEPARATOR
                .splitAsStream(pathValue)
                // java.io.File is kept for joining. Path.resolve would keep an empty entry relative ("command", not
                // "/command"), and it would discard the directory when the name is absolute ("/bin/sh" under "/usr/bin"
                // would become "/bin/sh"). File appends it instead, which the slash-name rules depend on.
                .map(dir -> new File(dir, command))
                .filter(file -> file.isFile() && file.canExecute())
                .map(PathResolver::toPath)
                .flatMap(Optional::stream)
                .findFirst();
    }

    // File replaces characters the path encoding cannot represent with '?', so a File that matched may name a different
    // file than the one the user typed. Such a candidate is skipped and the search continues (human decision,
    // 2026-12-01). Path.of is pure and does no I/O, so this check adds no file-system access.
    private static Optional<Path> toPath(File file) {
        try {
            return Optional.of(Path.of(file.getAbsolutePath()));
        } catch (InvalidPathException e) {
            return Optional.empty();
        }
    }
}
