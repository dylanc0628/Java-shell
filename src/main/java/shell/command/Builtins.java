package shell.command;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Registry of the shell's builtin commands ({@code exit}, {@code echo}, {@code type}, {@code pwd}, and {@code cd}).
 *
 * <p>{@link #BUILTIN_NAMES} exposes the exact key set of the backing command map so dispatch and the {@code type}
 * builtin share a single source of truth.
 *
 * <p>Instances are stateless and thread-safe.
 */
public final class Builtins {

    private static final Map<String, Command> COMMANDS = Map.of(
            "exit", new ExitCommand(),
            "echo", new EchoCommand(),
            "type", new TypeCommand(),
            "pwd", new PwdCommand(),
            "cd", new CdCommand());

    /**
     * Unmodifiable set of all registered builtin command names ({@code exit}, {@code echo}, {@code type}, {@code pwd},
     * and {@code cd}).
     */
    public static final Set<String> BUILTIN_NAMES = COMMANDS.keySet();

    /** Creates a registry of the shell's builtin commands. */
    public Builtins() {}

    /**
     * Looks up the builtin command registered under {@code name}.
     *
     * @param name the command name to look up; match is exact and case-sensitive; must not be {@code null}
     * @return the matching {@link Command}, or {@link Optional#empty()} if {@code name} is not a registered builtin
     * @throws NullPointerException if {@code name} is {@code null}
     */
    public Optional<Command> lookup(String name) {
        return Optional.ofNullable(COMMANDS.get(name));
    }
}
