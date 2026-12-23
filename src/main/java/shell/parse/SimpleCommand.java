package shell.parse;

import java.util.List;

/**
 * A single command invocation with its argument list and attached redirections.
 *
 * <p>Both lists are defensively copied via {@link List#copyOf} on construction, so later mutations to the caller's
 * lists do not affect this record and the returned lists are unmodifiable.
 *
 * @param args the command name and argument words in order; must not be {@code null} or contain {@code null} elements
 * @param redirections the redirections attached to this command in order; must not be {@code null} or contain
 *     {@code null} elements
 */
public record SimpleCommand(List<String> args, List<Redirection> redirections) {
    /**
     * Defensively copies {@code args} and {@code redirections} into unmodifiable lists.
     *
     * @throws NullPointerException if either list or any element in either list is {@code null}
     */
    public SimpleCommand {
        args = List.copyOf(args);
        redirections = List.copyOf(redirections);
    }
}
