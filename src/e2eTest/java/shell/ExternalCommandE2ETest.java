package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.support.InstalledShell;

/**
 * Characterization test for running an external command with arguments after a {@code cd}, through the installed
 * start script.
 *
 * <p>The expectations pin the current behavior, not a specification. Pinned: a quoted argument stays one argument and
 * a plain one is separate; the child runs in the shell's current directory after {@code cd} (its real {@code pwd} is
 * the canonical {@code sub} directory); {@code type} prints {@code hello is <absolute path>}. The child's output
 * goes straight to the shell's stdout, so the test checks its lines, not the exact stream. {@code $PWD} (the child's
 * inherited environment) is not asserted, because the shell does not update it on {@code cd}.
 */
class ExternalCommandE2ETest {

    @TempDir
    Path tempDir;

    @Test
    @Timeout(60)
    void externalCommand_afterCdWithQuotedArgs_getsSeparateArgsRealCwdAndTypeShowsAbsolutePath() throws Exception {
        Path work = Files.createDirectories(tempDir.resolve("work"));
        Path sub = Files.createDirectories(work.resolve("sub"));
        Path bin = Files.createDirectories(tempDir.resolve("bin"));
        Path home = Files.createDirectories(tempDir.resolve("home"));
        Path hello = bin.resolve("hello");
        Files.writeString(hello, """
                #!/bin/sh
                for a in "$@"; do echo "arg=[$a]"; done
                echo "cwd=[$(pwd)]"
                echo "env=[$PWD]"
                """);
        Files.setPosixFilePermissions(hello, PosixFilePermissions.fromString("rwxr-xr-x"));
        String stdin = "cd sub\nhello 'a b' c\ntype hello\nexit\n";

        InstalledShell.Result result = InstalledShell.run(stdin, work, bin, home);

        String realSub = sub.toRealPath().toString();
        assertThat(result.exitCode()).isZero();
        assertThat(result.stdout().lines())
                .anyMatch(l -> l.endsWith("arg=[a b]"))
                .anyMatch(l -> l.equals("arg=[c]"))
                .anyMatch(l -> l.equals("cwd=[" + realSub + "]"))
                .anyMatch(l -> l.endsWith("hello is " + hello));
        assertThat(result.stdout().lines().filter(l -> l.contains("arg="))).hasSize(2);
    }
}
