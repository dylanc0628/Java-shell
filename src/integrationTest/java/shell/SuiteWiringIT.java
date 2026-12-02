package shell;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SuiteWiringIT {

    @Test
    void integrationSuite_canReferenceMainFromProductionCode() {
        assertThat(Main.class.getName()).isEqualTo("shell.Main");
    }
}
