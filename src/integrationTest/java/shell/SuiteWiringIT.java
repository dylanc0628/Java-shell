package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class SuiteWiringIT {

    @Test
    void integrationSuite_canReferenceMainFromProductionCode() {
        List<String> tokens = Main.tokenize("echo hi");

        assertThat(tokens).containsExactly("echo", "hi");
    }
}
