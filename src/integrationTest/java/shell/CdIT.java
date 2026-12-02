package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import shell.support.ShellProcess;
import shell.support.ShellProcess.Result;

/**
 * Characterization tests for the {@code cd} builtin, run through {@link ShellProcess} as a child JVM.
 *
 * <p>The expectations pin the current behavior, not a specification. Tests tagged {@code suspected-bug} pin crashes
 * and a {@code null} path that M4 is scheduled to fix; they assert exception class names and exit codes, not line
 * numbers.
 */
class CdIT {

    private static final String PATH_VALUE = "/bin:/usr/bin";

    @TempDir
    Path cwd;

    @TempDir
    Path home;

    private Map<String, String> envWithHome() {
        return Map.of("PATH", PATH_VALUE, "HOME", home.toString());
    }

    private static Map<String, String> envWithoutHome() {
        return Map.of("PATH", PATH_VALUE);
    }

    @Test
    @Timeout(60)
    void cd_absoluteDirectory_printsNothingAndPwdShowsCanonicalPath(@TempDir Path target) throws IOException {
        Result result = ShellProcess.run(cwd, envWithHome(), "cd " + target + "\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + target.toRealPath() + "\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void cd_relativeDirectory_resolvesAgainstCurrentDirectory() throws IOException {
        Path sub = Files.createDirectory(cwd.resolve("sub"));

        Result result = ShellProcess.run(cwd, envWithHome(), "cd sub\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + sub.toRealPath() + "\n$ ");
    }

    @Test
    @Timeout(60)
    void cd_dotDot_goesToCanonicalParent() throws IOException {
        Path sub = Files.createDirectory(cwd.resolve("sub"));

        Result result = ShellProcess.run(sub, envWithHome(), "cd ..\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + cwd.toRealPath() + "\n$ ");
    }

    @Test
    @Timeout(60)
    void cd_pathWithDotAndDotDotSegments_isCanonicalized() throws IOException {
        Path sub = Files.createDirectory(cwd.resolve("sub"));

        Result result = ShellProcess.run(cwd, envWithHome(), "cd sub/../sub/.\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + sub.toRealPath() + "\n$ ");
    }

    @Test
    @Timeout(60)
    void cd_symlinkToDirectory_pwdShowsRealPath() throws IOException {
        Path real = Files.createDirectory(cwd.resolve("real"));
        Files.createSymbolicLink(cwd.resolve("link"), real);

        Result result = ShellProcess.run(cwd, envWithHome(), "cd link\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + real.toRealPath() + "\n$ ");
    }

    @Test
    @Timeout(60)
    void cd_tilde_goesToCanonicalHome() throws IOException {
        Result result = ShellProcess.run(cwd, envWithHome(), "cd ~\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + home.toRealPath() + "\n$ ");
    }

    @Test
    @Timeout(60)
    void cd_tildeSlashSubdirectory_goesToHomeSubdirectory() throws IOException {
        Path x = Files.createDirectory(home.resolve("x"));

        Result result = ShellProcess.run(cwd, envWithHome(), "cd ~/x\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + x.toRealPath() + "\n$ ");
    }

    @Test
    @Timeout(60)
    void cd_tildeFollowedByName_isPlainRelativePath() {
        Result result = ShellProcess.run(cwd, envWithHome(), "cd ~x\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ cd: ~x: No such file or directory\n$ ");
    }

    @Test
    @Timeout(60)
    void cd_missingDirectory_printsErrorOnStdoutAndKeepsDirectory() throws IOException {
        Result result = ShellProcess.run(cwd, envWithHome(), "cd nosuch\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ cd: nosuch: No such file or directory\n$ " + cwd + "\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void cd_regularFile_printsErrorOnStdoutAndKeepsDirectory() throws IOException {
        Files.writeString(cwd.resolve("file.txt"), "x");

        Result result = ShellProcess.run(cwd, envWithHome(), "cd file.txt\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ cd: file.txt: No such file or directory\n$ " + cwd + "\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void cd_missingDirectoryUnderTilde_showsExpandedPathInMessage() {
        Result result = ShellProcess.run(cwd, envWithHome(), "cd ~/nosuch\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ cd: " + home + "/nosuch: No such file or directory\n$ ");
    }

    @Test
    @Timeout(60)
    void cd_extraArguments_onlyFirstArgumentCounts() throws IOException {
        Path sub = Files.createDirectory(cwd.resolve("sub"));
        Files.createDirectory(cwd.resolve("other"));

        Result result = ShellProcess.run(cwd, envWithHome(), "cd sub other\npwd\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ $ " + sub.toRealPath() + "\n$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void cd_noArgument_crashesWithIndexOutOfBounds() {
        Result result = ShellProcess.run(cwd, envWithHome(), "cd\nexit\n");

        assertThat(result.stderr()).contains("IndexOutOfBoundsException");
        assertThat(result.exitCode()).isEqualTo(1);
        assertThat(result.stdout()).isEqualTo("$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void cd_tildeWithHomeUnset_crashesWithNullPointerException() {
        Result result = ShellProcess.run(cwd, envWithoutHome(), "cd ~\nexit\n");

        assertThat(result.stderr()).contains("NullPointerException");
        assertThat(result.exitCode()).isEqualTo(1);
        assertThat(result.stdout()).isEqualTo("$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void cd_tildeSlashWithHomeUnset_reportsNullPathWithoutCrashing() {
        Result result = ShellProcess.run(cwd, envWithoutHome(), "cd ~/x\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ cd: null/x: No such file or directory\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }
}
