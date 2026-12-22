package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;
import shell.support.ShellProcess;
import shell.support.ShellProcess.Result;

/**
 * Characterization tests for the PATH lookup ({@code PathResolver}), observed through {@code type} and command
 * execution in a child JVM started by {@link ShellProcess}.
 *
 * <p>Most expectations pin pre-existing behavior. Two approved changes (human decision, 2026-12-01) are pinned here
 * as well: a {@code PATH} value of {@code ""} finds nothing (the old code searched {@code /}), and a candidate whose
 * name the path encoding cannot represent is skipped, so the search continues (the old code matched a
 * {@code ?}-substituted file). Empty {@code PATH} entries inside a non-empty value are pinned as not searching the
 * working directory. Tests tagged {@code suspected-bug} pin the handling of command names that contain a slash: such a
 * name is joined to each {@code PATH} directory instead of being used as given. M4-06 is scheduled to fix this, and
 * those tests will need new expectations then.
 *
 * <p>Not pinned: running a slash name that resolves through a joined {@code PATH} directory to the real
 * {@code /bin/sh} (for example, {@code bin/sh} under a {@code PATH} entry). That child process shares stdin with the
 * shell and consumes the remaining input, so its output is non-deterministic. Only {@code type} is checked for that
 * case.
 */
class PathLookupIT {

    @TempDir
    Path cwd;

    private static Path script(Path dir, String name, String body) throws IOException {
        Path file = dir.resolve(name);
        Files.writeString(file, "#!/bin/sh\n" + body + "\n");
        assertThat(file.toFile().setExecutable(true)).isTrue();
        return file;
    }

    private static void requireHostShell() {
        Path sh = Path.of("/bin/sh");
        assertThat(Files.isRegularFile(sh))
                .as("precondition: /bin/sh is a file")
                .isTrue();
        assertThat(Files.isExecutable(sh))
                .as("precondition: /bin/sh is executable")
                .isTrue();
    }

    private static Map<String, String> path(String value) {
        return Map.of("PATH", value);
    }

    @Test
    @Timeout(60)
    void lookup_commandInTwoPathDirs_typeReportsFirstDir(@TempDir Path first, @TempDir Path second) throws IOException {
        Path expected = script(first, "hello", "echo first");
        script(second, "hello", "echo second");

        Result result = ShellProcess.run(cwd, path(first + ":" + second), "type hello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello is " + expected + "\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void lookup_commandInTwoPathDirs_executionRunsFirstDir(@TempDir Path first, @TempDir Path second)
            throws IOException {
        script(first, "hello", "echo first");
        script(second, "hello", "echo second");

        Result result = ShellProcess.run(cwd, path(first + ":" + second), "hello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ first\n$ ");
        assertThat(result.stderr()).isEmpty();
    }

    @Test
    @Timeout(60)
    void lookup_nonExecutableFileInEarlierDir_isSkipped(@TempDir Path first, @TempDir Path second) throws IOException {
        Files.writeString(first.resolve("hello"), "#!/bin/sh\necho first\n");
        Path expected = script(second, "hello", "echo second");

        Result result = ShellProcess.run(cwd, path(first + ":" + second), "type hello\nhello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello is " + expected + "\n$ second\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_directoryNamedLikeCommandInEarlierDir_isSkipped(@TempDir Path first, @TempDir Path second)
            throws IOException {
        Files.createDirectory(first.resolve("hello"));
        Path expected = script(second, "hello", "echo second");

        Result result = ShellProcess.run(cwd, path(first + ":" + second), "type hello\nhello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello is " + expected + "\n$ second\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_onlyNonExecutableFileOrDirectory_reportsNotFound(@TempDir Path first, @TempDir Path second)
            throws IOException {
        Files.writeString(first.resolve("hello"), "#!/bin/sh\necho first\n");
        Files.createDirectory(second.resolve("hello"));

        Result result = ShellProcess.run(cwd, path(first + ":" + second), "type hello\nhello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello: not found\n$ hello: command not found\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_pathUnset_typeAndExecutionReportNotFound() {
        Result result = ShellProcess.run(cwd, Map.of(), "type ls\nls\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ ls: not found\n$ ls: command not found\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void lookup_emptyPathValue_doesNotFindExecutableInWorkingDirectory() throws IOException {
        script(cwd, "hello", "echo cwd");

        Result result = ShellProcess.run(cwd, path(""), "type hello\nhello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello: not found\n$ hello: command not found\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_leadingEmptyEntry_doesNotFindWorkingDirectoryButLaterEntriesStillWork(@TempDir Path other)
            throws IOException {
        script(cwd, "hello", "echo cwd");
        Path expected = script(other, "tool", "echo tool");

        Result result = ShellProcess.run(cwd, path(":" + other), "type hello\nhello\ntype tool\nexit\n");

        assertThat(result.stdout())
                .isEqualTo("$ hello: not found\n$ hello: command not found\n$ tool is " + expected + "\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_middleEmptyEntry_doesNotFindWorkingDirectoryButLaterEntriesStillWork(
            @TempDir Path first, @TempDir Path last) throws IOException {
        script(cwd, "hello", "echo cwd");
        Path expected = script(last, "tool", "echo tool");

        Result result = ShellProcess.run(cwd, path(first + "::" + last), "type hello\nhello\ntype tool\nexit\n");

        assertThat(result.stdout())
                .isEqualTo("$ hello: not found\n$ hello: command not found\n$ tool is " + expected + "\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_trailingEmptyEntry_doesNotFindWorkingDirectory(@TempDir Path first) throws IOException {
        script(cwd, "hello", "echo cwd");

        Result result = ShellProcess.run(cwd, path(first + ":"), "type hello\nhello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello: not found\n$ hello: command not found\n$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void lookup_dotSlashNameWithExecutableOnlyInWorkingDirectory_reportsNotFound(@TempDir Path binDir)
            throws IOException {
        script(cwd, "hello", "echo cwd");

        Result result = ShellProcess.run(cwd, path(binDir.toString()), "type ./hello\n./hello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ ./hello: not found\n$ ./hello: command not found\n$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void lookup_absolutePathName_isJoinedToPathDirAndNotFound() {
        requireHostShell();
        Result result = ShellProcess.run(cwd, path("/bin:/usr/bin"), "type /bin/sh\n/bin/sh -c true\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ /bin/sh: not found\n$ /bin/sh: command not found\n$ ");
    }

    // characterization: suspected bug
    @Test
    @Tag("suspected-bug")
    @Timeout(60)
    void lookup_absolutePathName_typeFindsItUnderPathDirWhenSameRelativeLocationExists(@TempDir Path root)
            throws IOException {
        Files.createDirectory(root.resolve("bin"));
        Path nested = script(root.resolve("bin"), "sh", "echo nested");

        Result result = ShellProcess.run(cwd, path(root.toString()), "type /bin/sh\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ /bin/sh is " + nested + "\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_emptyEntryWithRelativeSlashName_resolvesAgainstFilesystemRoot(@TempDir Path other) {
        requireHostShell();
        Result result = ShellProcess.run(cwd, path(":" + other), "type bin/sh\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ bin/sh is /bin/sh\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_emptyPathValueWithRelativeSlashName_typeReportsNotFound() {
        requireHostShell();
        Result result = ShellProcess.run(cwd, path(""), "type bin/sh\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ bin/sh: not found\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_emptyPathValueWithRelativeSlashName_executionReportsCommandNotFound() {
        requireHostShell();

        Result result = ShellProcess.run(cwd, path(""), "bin/sh\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ bin/sh: command not found\n$ ");
        assertThat(result.exitCode()).isZero();
    }

    @Test
    @Timeout(60)
    void lookup_relativePathEntry_typePrintsEntryResolvedAgainstWorkingDirectory() throws IOException {
        Path rel = Files.createDirectory(cwd.resolve("rel"));
        script(rel, "hello", "echo rel");

        Result result = ShellProcess.run(cwd, path("rel"), "type hello\nhello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello is " + cwd.toRealPath() + "/rel/hello\n$ rel\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_entryWithTrailingAndDoubleSlashes_typePrintsNormalizedPath(@TempDir Path dir) throws IOException {
        Path expected = script(dir, "hello", "echo hi");

        Result result = ShellProcess.run(cwd, path(dir + "//"), "type hello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello is " + expected + "\n$ ");
    }

    @Test
    @Timeout(60)
    void lookup_entryWithDotSegment_typePrintsDotSegmentUnnormalized(@TempDir Path dir) throws IOException {
        script(dir, "hello", "echo hi");

        Result result = ShellProcess.run(cwd, path(dir + "/./"), "type hello\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ hello is " + dir + "/./hello\n$ ");
    }

    @Test
    @EnabledOnOs(value = OS.LINUX, disabledReason = "needs ASCII path encoding")
    @Timeout(60)
    void lookup_nameUnrepresentableInPathEncoding_isNotFoundAndShellKeepsRunning(@TempDir Path dir) throws IOException {
        Path decoy = script(dir, "t?ol", "echo decoy-ran");
        assertThat(decoy).exists();

        Result result = ShellProcess.run(cwd, path(dir.toString()), "type t\u00e9ol\nt\u00e9ol\necho alive\nexit\n");

        assertThat(result.stdout()).isEqualTo("$ t?ol: not found\n$ t?ol: command not found\n$ alive\n$ ");
        assertThat(result.stderr()).isEmpty();
        assertThat(result.exitCode()).isZero();
    }
}
