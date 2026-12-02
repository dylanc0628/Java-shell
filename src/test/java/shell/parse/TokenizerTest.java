package shell.parse;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Characterization tests that pin the current behavior of {@link Tokenizer#tokenize(String)}.
 *
 * <p>The expected values describe what the code does today, including the cases where it accepts input silently
 * (unterminated quotes) or treats operators as ordinary characters. They are not a specification. M3-01 moved these
 * cases here unchanged, and M5-01 migrates them when the tokenizer starts emitting redirection
 * operators.
 */
class TokenizerTest {

    private static Arguments row(String input, String... expected) {
        return Arguments.of(input, List.of(expected));
    }

    private static void assertTokens(String input, List<String> expected) {
        assertThat(Tokenizer.tokenize(input)).containsExactlyElementsOf(expected);
    }

    static Stream<Arguments> whitespace() {
        return Stream.of(
                row("echo hello   world", "echo", "hello", "world"),
                row("  echo hi  ", "echo", "hi"),
                row("\t echo\thi \t", "echo", "hi"),
                row(""),
                row("   "));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" -> {1}")
    @MethodSource("whitespace")
    void tokenize_whitespaceSeparatesWordsAndIsIgnoredAtEdges(String input, List<String> expected) {
        assertTokens(input, expected);
    }

    static Stream<Arguments> singleQuotes() {
        return Stream.of(row("'a  b'", "a  b"), row("'a\\b'", "a\\b"), row("'a\"b'", "a\"b"));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("singleQuotes")
    void tokenize_singleQuotesKeepEverythingLiterally(String input, List<String> expected) {
        assertTokens(input, expected);
    }

    static Stream<Arguments> doubleQuotes() {
        return Stream.of(
                row("\"a  b\"", "a  b"),
                row("\"a\\\"b\"", "a\"b"),
                row("\"a\\\\b\"", "a\\b"),
                row("\"a\\$b\"", "a$b"),
                row("\"a\\`b\"", "a`b"),
                row("\"a\\nb\"", "a\\nb"),
                row("\"a'b\"", "a'b"));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("doubleQuotes")
    void tokenize_doubleQuotesKeepSpacesAndUnescapeOnlySpecialCharacters(String input, List<String> expected) {
        assertTokens(input, expected);
    }

    static Stream<Arguments> backslashOutsideQuotes() {
        return Stream.of(row("a\\ b", "a b"), row("\\'", "'"), row("\\\"", "\""), row("a\\", "a"), row("\\", ""));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("backslashOutsideQuotes")
    void tokenize_backslashOutsideQuotesEscapesNextCharacter(String input, List<String> expected) {
        assertTokens(input, expected);
    }

    static Stream<Arguments> adjacentParts() {
        return Stream.of(row("'a'\"b\"c", "abc"), row("a' 'b", "a b"), row("echo ''", "echo", ""), row("\"\"", ""));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("adjacentParts")
    void tokenize_adjacentPartsJoinAndEmptyQuotesMakeEmptyWord(String input, List<String> expected) {
        assertTokens(input, expected);
    }

    static Stream<Arguments> unterminatedQuotes() {
        return Stream.of(row("'abc", "abc"), row("echo \"a b", "echo", "a b"));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("unterminatedQuotes")
    void tokenize_unterminatedQuotesAreAcceptedSilently(String input, List<String> expected) {
        assertTokens(input, expected);
    }

    static Stream<Arguments> operatorCharacters() {
        return Stream.of(
                row("echo a>f", "echo", "a>f"), row("a | b", "a", "|", "b"), row("a|b", "a|b"), row("2>", "2>"));
    }

    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("operatorCharacters")
    void tokenize_operatorCharactersAreOrdinaryWordCharacters(String input, List<String> expected) {
        assertTokens(input, expected);
    }

    @Test
    void tokenize_splitsSimpleCommandIntoWords() {
        List<String> tokens = Tokenizer.tokenize("echo hi");

        assertThat(tokens).containsExactly("echo", "hi");
    }
}
