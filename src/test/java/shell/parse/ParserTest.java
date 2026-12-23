package shell.parse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ParserTest {

    @Test
    void parse_words_returnsPipelineWithSingleSimpleCommand() {
        Pipeline pipeline = Parser.parse(List.of("echo", "a"));

        assertThat(pipeline.commands()).containsExactly(new SimpleCommand(List.of("echo", "a"), List.of()));
    }

    @Test
    void parse_emptyList_returnsSingleSimpleCommandWithEmptyArgs() {
        Pipeline pipeline = Parser.parse(List.of());

        assertThat(pipeline.commands()).containsExactly(new SimpleCommand(List.of(), List.of()));
    }

    @Test
    void parse_singleEmptyString_preservesEmptyStringArg() {
        Pipeline pipeline = Parser.parse(List.of(""));

        assertThat(pipeline.commands()).containsExactly(new SimpleCommand(List.of(""), List.of()));
    }

    @Test
    void parse_mutatingInputListAfterParsing_doesNotChangeCommand() {
        List<String> words = new ArrayList<>(List.of("echo", "a"));

        Pipeline pipeline = Parser.parse(words);
        words.set(0, "ls");
        words.add("b");

        assertThat(pipeline.commands()).containsExactly(new SimpleCommand(List.of("echo", "a"), List.of()));
        assertThatThrownBy(() -> pipeline.commands().getFirst().args().add("c"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> pipeline.commands().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void simpleCommand_mutatingInputListsAfterConstruction_doesNotChangeRecord() {
        List<String> args = new ArrayList<>(List.of("echo", "a"));
        List<Redirection> redirections = new ArrayList<>(List.of(new Redirection(1, "out.txt", false)));

        SimpleCommand command = new SimpleCommand(args, redirections);
        args.add("b");
        redirections.clear();

        assertThat(command.args()).containsExactly("echo", "a");
        assertThat(command.redirections()).containsExactly(new Redirection(1, "out.txt", false));
        assertThatThrownBy(() -> command.args().add("c")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> command.redirections().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void pipeline_mutatingInputListAfterConstruction_doesNotChangeRecord() {
        SimpleCommand command = new SimpleCommand(List.of("echo", "a"), List.of());
        List<SimpleCommand> commands = new ArrayList<>(List.of(command));

        Pipeline pipeline = new Pipeline(commands);
        commands.clear();

        assertThat(pipeline.commands()).containsExactly(command);
        assertThatThrownBy(() -> pipeline.commands().clear()).isInstanceOf(UnsupportedOperationException.class);
    }
}
