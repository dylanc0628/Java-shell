package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class SuiteWiringE2ETest {

    @Test
    void e2eSuite_installDirPointsAtInstalledStartScript() {
        String installDir = System.getProperty("shell.installDir");
        assertThat(installDir).as("system property shell.installDir").isNotNull();

        Path dir = Path.of(installDir);
        assertThat(dir.toString()).endsWith("build/install/java-shell");
        Path script = dir.resolve("bin/java-shell");
        assertThat(script).exists();
        assertThat(Files.isExecutable(script)).isTrue();
    }
}
