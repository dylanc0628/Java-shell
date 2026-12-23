package shell.parse;

import java.util.List;

/**
 * An ordered sequence of commands forming a pipeline. A single unpiped command is represented as a pipeline of size 1.
 *
 * <p>The {@code commands} list is defensively copied via {@link List#copyOf} on construction, so later mutations to the
 * caller's list do not affect this record and the returned list is unmodifiable.
 *
 * @param commands the commands in pipeline order; must not be {@code null} or contain {@code null} elements
 */
public record Pipeline(List<SimpleCommand> commands) {
    /**
     * Defensively copies {@code commands} into an unmodifiable list.
     *
     * @throws NullPointerException if {@code commands} or any element in it is {@code null}
     */
    public Pipeline {
        commands = List.copyOf(commands);
    }
}
