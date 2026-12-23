package shell.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Unit tests for {@link Builtins}. */
class BuiltinsTest {

    @Test
    void builtinNames_containsExactlyTheFiveBuiltins() {
        assertThat(Builtins.BUILTIN_NAMES).containsExactlyInAnyOrder("exit", "echo", "type", "pwd", "cd");
    }

    @Test
    void builtinNames_isUnmodifiable() {
        assertThatThrownBy(() -> Builtins.BUILTIN_NAMES.add("other")).isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"exit", "echo", "type", "pwd", "cd"})
    void lookup_knownBuiltinName_returnsCommand(String name) {
        Builtins builtins = new Builtins();

        Optional<Command> result = builtins.lookup(name);

        assertThat(result).isPresent();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ECHO", "ls", "nosuch"})
    void lookup_unknownName_returnsEmpty(String name) {
        Builtins builtins = new Builtins();

        Optional<Command> result = builtins.lookup(name);

        assertThat(result).isEmpty();
    }
}
