package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class MainTokenizeSmokeTest {

    @Test
    void tokenize_splitsSimpleCommandIntoWords() {
        List<String> tokens = Main.tokenize("echo hi");

        assertThat(tokens).containsExactly("echo", "hi");
    }
}
