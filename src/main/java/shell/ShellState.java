package shell;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Mutable session state for a running shell instance: the current working directory, an immutable snapshot of the
 * environment variables, and whether termination has been requested.
 *
 * <p>Instances are not thread-safe and are intended to be owned by a single shell execution flow.
 */
public final class ShellState {

    private Path currentDir;
    private final Map<String, String> env;
    private boolean exitRequested;

    /**
     * Creates shell state initialized with {@code currentDir} and a defensive copy of {@code env}, with
     * {@link #exitRequested()} initially {@code false}.
     *
     * <p>Subsequent modifications to the caller's {@code env} map have no effect on this instance.
     *
     * @param currentDir the initial working directory of the shell
     * @param env the environment variables visible to the shell; must not be {@code null}
     * @throws NullPointerException if {@code env} is {@code null}
     */
    public ShellState(Path currentDir, Map<String, String> env) {
        this.currentDir = currentDir;
        this.env = new HashMap<>(env);
    }

    /**
     * Returns the shell's current working directory.
     *
     * @return the current working directory, updated by {@link #changeDir(Path)}
     */
    public Path currentDir() {
        return currentDir;
    }

    /**
     * Updates the shell's current working directory to {@code dir}.
     *
     * @param dir the new current working directory
     */
    public void changeDir(Path dir) {
        this.currentDir = dir;
    }

    /**
     * Returns an unmodifiable view of the shell's copied environment map.
     *
     * <p>Subsequent mutations to the map passed to {@link #ShellState(Path, Map)} are not reflected in the returned
     * view, and mutating the returned map throws {@link UnsupportedOperationException}.
     *
     * @return an unmodifiable map of environment variables for this shell state
     */
    public Map<String, String> env() {
        return Collections.unmodifiableMap(env);
    }

    /**
     * Looks up an environment variable by {@code name} in the copied environment map.
     *
     * @param name the variable name to look up (for example, {@code "PATH"} or {@code "HOME"})
     * @return the variable's value, or {@link Optional#empty()} if {@code name} is absent or mapped to {@code null}
     */
    public Optional<String> env(String name) {
        return Optional.ofNullable(env.get(name));
    }

    /**
     * Reports whether shell termination has been requested.
     *
     * @return {@code true} after {@link #requestExit()} has been called; {@code false} initially
     */
    public boolean exitRequested() {
        return exitRequested;
    }

    /** Marks that the shell should stop after the current command finishes. */
    public void requestExit() {
        this.exitRequested = true;
    }
}
