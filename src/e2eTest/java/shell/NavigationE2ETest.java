package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.support.InstalledShell;

/**
 * Characterization test for a navigation and lookup session, run through the installed start script.
 *
 * <p>The expectations pin the current behavior, not a specification. Pinned: {@code pwd} and {@code cd} move through a
 * subdirectory and back, printing canonical paths; {@code type} reports a builtin and an unknown name; an unknown
 * command reports {@code command not found}; the session exits with code 0. The {@code not found} messages are
 * pinned on stdout, as they are today. Stderr is not asserted.
 */
class NavigationE2ETest {

    @TempDir
    Path tempDir;

    @Test
    @Timeout(60)
    void navigationSession_pwdCdTypeAndUnknownCommand_printsDirsLookupsAndExitsZero() throws Exception {
        Path work = Files.createDirectories(tempDir.resolve("work"));
        Path sub = Files.createDirectories(work.resolve("sub"));
        Path bin = Files.createDirectories(tempDir.resolve("bin"));
        Path home = Files.createDirectories(tempDir.resolve("home"));
        String stdin = "pwd\ncd sub\npwd\ncd ..\ntype echo\ntype nosuch\nnosuch\nexit\n";

        InstalledShell.Result result = InstalledShell.run(stdin, work, bin, home);

        String expected = "$ " + work.toRealPath() + "\n"
                + "$ $ " + sub.toRealPath() + "\n"
                + "$ $ echo is a shell builtin\n"
                + "$ nosuch: not found\n"
                + "$ nosuch: command not found\n"
                + "$ ";
        assertThat(result.stdout()).isEqualTo(expected);
        assertThat(result.exitCode()).isZero();
    }
}
