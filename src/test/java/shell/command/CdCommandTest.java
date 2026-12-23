package shell.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import shell.Io;
import shell.ShellState;

/** Unit tests for {@link CdCommand}. */
class CdCommandTest {

    @TempDir
    Path tempDir;

    @Test
    void run_absoluteDirectory_setsCanonicalCurrentDirAndPrintsNothing(@TempDir Path target) throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());

        runCd(List.of("cd", target.toString()), state, "", "");

        assertThat(state.currentDir()).isEqualTo(target.toRealPath());
    }

    @Test
    void run_relativeDirectory_setsCanonicalCurrentDirAndPrintsNothing() throws IOException {
        Path sub = Files.createDirectory(tempDir.resolve("sub"));
        ShellState state = new ShellState(tempDir, Map.of());

        runCd(List.of("cd", "sub"), state, "", "");

        assertThat(state.currentDir()).isEqualTo(sub.toRealPath());
    }

    @Test
    void run_dotDotPath_setsCanonicalParentDirAndPrintsNothing() throws IOException {
        Path sub = Files.createDirectory(tempDir.resolve("sub"));
        ShellState state = new ShellState(sub, Map.of());

        runCd(List.of("cd", ".."), state, "", "");

        assertThat(state.currentDir()).isEqualTo(tempDir.toRealPath());
    }

    @Test
    void run_symlinkToDirectory_resolvesSymlinkToCanonicalDirAndPrintsNothing() throws IOException {
        Path real = Files.createDirectory(tempDir.resolve("real"));
        Files.createSymbolicLink(tempDir.resolve("link"), real);
        ShellState state = new ShellState(tempDir, Map.of());

        runCd(List.of("cd", "link"), state, "", "");

        assertThat(state.currentDir()).isEqualTo(real.toRealPath());
    }

    @Test
    void run_tilde_setsCurrentDirToCanonicalHomeFromStateEnv(@TempDir Path home) throws IOException {
        ShellState state = new ShellState(tempDir, Map.of("HOME", home.toString()));

        runCd(List.of("cd", "~"), state, "", "");

        assertThat(state.currentDir()).isEqualTo(home.toRealPath());
    }

    @Test
    void run_tildeSlashSubdir_setsCurrentDirToCanonicalHomeSubdir(@TempDir Path home) throws IOException {
        Path sub = Files.createDirectory(home.resolve("x"));
        ShellState state = new ShellState(tempDir, Map.of("HOME", home.toString()));

        runCd(List.of("cd", "~/x"), state, "", "");

        assertThat(state.currentDir()).isEqualTo(sub.toRealPath());
    }

    @Test
    void run_tildeFollowedByName_treatsAsRelativePath(@TempDir Path home) throws IOException {
        Path tildeX = Files.createDirectory(tempDir.resolve("~x"));
        ShellState state = new ShellState(tempDir, Map.of("HOME", home.toString()));

        runCd(List.of("cd", "~x"), state, "", "");

        assertThat(state.currentDir()).isEqualTo(tildeX.toRealPath());
    }

    @Test
    void run_missingDirectory_printsErrorToOutAndLeavesCurrentDirUnchanged() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());

        runCd(List.of("cd", "nosuch"), state, "cd: nosuch: No such file or directory\n", "");

        assertThat(state.currentDir()).isEqualTo(tempDir);
    }

    @Test
    void run_regularFile_printsErrorToOutAndLeavesCurrentDirUnchanged() throws IOException {
        Files.writeString(tempDir.resolve("file.txt"), "x");
        ShellState state = new ShellState(tempDir, Map.of());

        runCd(List.of("cd", "file.txt"), state, "cd: file.txt: No such file or directory\n", "");

        assertThat(state.currentDir()).isEqualTo(tempDir);
    }

    @Test
    void run_missingDirectoryUnderTilde_printsExpandedPathErrorToOutAndLeavesCurrentDirUnchanged(@TempDir Path home)
            throws IOException {
        ShellState state = new ShellState(tempDir, Map.of("HOME", home.toString()));

        runCd(List.of("cd", "~/nosuch"), state, "cd: " + home + "/nosuch: No such file or directory\n", "");

        assertThat(state.currentDir()).isEqualTo(tempDir);
    }

    @Test
    void run_invalidPathWithNulByte_printsErrorToOutAndLeavesCurrentDirUnchanged() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());

        runCd(List.of("cd", "bad\0dir"), state, "cd: bad\0dir: No such file or directory\n", "");

        assertThat(state.currentDir()).isEqualTo(tempDir);
    }

    @Test
    void run_invalidPathUnderTildeWithNulByte_printsExpandedPathErrorAndLeavesCurrentDirUnchanged(@TempDir Path home)
            throws IOException {
        ShellState state = new ShellState(tempDir, Map.of("HOME", home.toString()));

        runCd(List.of("cd", "~/bad\0dir"), state, "cd: " + home + "/bad\0dir: No such file or directory\n", "");

        assertThat(state.currentDir()).isEqualTo(tempDir);
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    void run_tildeWithHomeAbsent_throwsNullPointerException() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new CdCommand();

            assertThatThrownBy(() -> command.run(List.of("cd", "~"), state, new Io(in, out, err)))
                    .isInstanceOf(NullPointerException.class);
        }
        assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEmpty();
        assertThat(state.currentDir()).isEqualTo(tempDir);
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    void run_tildeSlashWithHomeAbsent_printsNullPathErrorAndLeavesCurrentDirUnchanged() throws IOException {
        ShellState state = new ShellState(tempDir, Map.of());

        runCd(List.of("cd", "~/x"), state, "cd: null/x: No such file or directory\n", "");

        assertThat(state.currentDir()).isEqualTo(tempDir);
    }

    private void runCd(List<String> args, ShellState state, String expectedOut, String expectedErr) throws IOException {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        try (InputStream in = new ByteArrayInputStream(new byte[0]);
                PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
                PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8)) {
            Command command = new CdCommand();
            command.run(args, state, new Io(in, out, err));
        }
        assertThat(outBytes.toString(StandardCharsets.UTF_8)).isEqualTo(expectedOut);
        assertThat(errBytes.toString(StandardCharsets.UTF_8)).isEqualTo(expectedErr);
    }
}
