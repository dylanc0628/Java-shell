package shell.parse;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits a command line into words, using the shell quoting rules below.
 *
 * <p>Rules, as implemented:
 *
 * <ul>
 *   <li>Unquoted whitespace ({@link Character#isWhitespace(char)}) ends a word. Leading, trailing and repeated
 *       whitespace produce no empty words.
 *   <li>An unquoted {@code \} takes the next character literally. A {@code \} at the very end of the input is dropped.
 *   <li>Inside single quotes ({@code '...'}) every character is literal, including whitespace, {@code \} and
 *       {@code "}. There is no escape syntax.
 *   <li>Inside double quotes ({@code "..."}) whitespace is literal. A {@code \} escapes only {@code "}, {@code \},
 *       {@code $} and {@code `}. Before any other character, the {@code \} is kept.
 *   <li>Quoted and unquoted parts join into one word: {@code 'a'"b"c} is {@code abc}. An empty pair of quotes
 *       ({@code ''} or {@code ""}) still makes a word, so {@code echo ''} yields two words.
 *   <li>An unterminated quote is not an error. The quoted part runs to the end of the input and its text is kept.
 *   <li>Operators such as {@code |}, {@code >} and {@code <} have no special meaning. They are ordinary word
 *       characters.
 * </ul>
 *
 * <p>The tokenizer does not expand variables, globs or {@code ~}. It is a utility class and cannot be instantiated.
 * The behavior for unterminated quotes and operator characters is pinned by {@code TokenizerTest}.
 */
public final class Tokenizer {
    private Tokenizer() {}

    /**
     * Splits {@code input} into words according to the rules in the class description.
     *
     * <p>The method is stateless and thread-safe. It runs in O(n) time and uses O(n) extra space, where n is the length
     * of {@code input}.
     *
     * @param input the command line to split; must not be {@code null}
     * @return the words in input order. The list is new and mutable, and it is empty if {@code input} contains no
     *     words (for example, empty or whitespace-only input)
     * @throws NullPointerException if {@code input} is {@code null}
     */
    public static List<String> tokenize(String input) {
        List<String> args = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inToken = false;
        boolean inSingle = false;
        boolean inDouble = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (inSingle) {
                if (c == '\'') {
                    inSingle = false;
                } else {
                    cur.append(c);
                }
            } else if (inDouble) {
                if (c == '\"') {
                    inDouble = false;
                } else if (c == '\\' && i + 1 < input.length() && "\"\\$`".indexOf(input.charAt(i + 1)) >= 0) {
                    cur.append(input.charAt(++i));
                } else {
                    cur.append(c);
                }
            } else if (c == '\\') {
                if (i + 1 < input.length()) {
                    cur.append(input.charAt(++i));
                }
                inToken = true;
            } else if (c == '\'') {
                inSingle = true;
                inToken = true;
            } else if (c == '\"') {
                inDouble = true;
                inToken = true;
            } else if (Character.isWhitespace(c)) {
                if (inToken) {
                    args.add(cur.toString());
                    cur.setLength(0);
                    inToken = false;
                }
            } else {
                cur.append(c);
                inToken = true;
            }
        }
        if (inToken) {
            args.add(cur.toString());
        }
        return args;
    }
}
