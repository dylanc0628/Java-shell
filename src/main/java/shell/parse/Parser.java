package shell.parse;

import java.util.List;

/**
 * Parses tokenized command-line words into a {@link Pipeline} of {@link SimpleCommand} records.
 *
 * <p>Currently, operators and redirections are not yet parsed; {@link #parse(List)} wraps the given words directly in
 * a single {@link SimpleCommand} with no redirections. It is a utility class and cannot be instantiated.
 */
public final class Parser {
    private Parser() {}

    /**
     * Wraps {@code words} into a {@link Pipeline} containing one {@link SimpleCommand} with no redirections.
     *
     * <p>An empty {@code words} list yields a single {@link SimpleCommand} with empty {@code args}. An entry equal to
     * {@code ""} is preserved as-is. The returned records hold immutable defensive copies, so mutating {@code words}
     * after this call does not affect the returned {@link Pipeline}.
     *
     * @param words the tokenized words for the command; must not be {@code null} or contain {@code null} elements
     * @return an immutable {@link Pipeline} containing one {@link SimpleCommand} with the copied words and no
     *     redirections
     * @throws NullPointerException if {@code words} or any element in it is {@code null}
     */
    public static Pipeline parse(List<String> words) {
        return new Pipeline(List.of(new SimpleCommand(words, List.of())));
    }
}
