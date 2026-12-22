package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Unit tests for {@link PathResolver}. */
class PathResolverTest {

    @TempDir
    Path tempDir;

    private Path executable(Path dir, String name) throws IOException {
        Files.createDirectories(dir);
        Path file = dir.resolve(name);
        Files.writeString(file, "#!/bin/sh\n");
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

    @Test
    void find_commandInTwoPathDirs_returnsAbsolutePathFromFirstDir() throws IOException {
        Path first = tempDir.resolve("first");
        Path second = tempDir.resolve("second");
        Path expected = executable(first, "tool");
        executable(second, "tool");
        String pathValue = first + ":" + second;

        Optional<Path> found = new PathResolver(pathValue).find("tool");

        assertThat(found).contains(expected);
        assertThat(found.orElseThrow().isAbsolute()).isTrue();
    }

    @Test
    void find_nullPath_returnsEmpty() {
        Optional<Path> found = new PathResolver(null).find("tool");

        assertThat(found).isEmpty();
    }

    @Test
    void find_emptyPath_returnsEmpty() {
        requireHostShell();
        Optional<Path> found = new PathResolver("").find("bin/sh");

        assertThat(found).isEmpty();
    }

    @Test
    void find_directoryNamedLikeCommandInEarlierDir_isSkipped() throws IOException {
        Path first = tempDir.resolve("first");
        Path second = tempDir.resolve("second");
        Files.createDirectories(first.resolve("tool"));
        Path expected = executable(second, "tool");

        Optional<Path> found = new PathResolver(first + ":" + second).find("tool");

        assertThat(found).contains(expected);
    }

    @Test
    void find_nonExecutableFileInEarlierDir_isSkippedAndLaterExecutableFound() throws IOException {
        Path first = tempDir.resolve("first");
        Path second = tempDir.resolve("second");
        Files.createDirectories(first);
        Files.writeString(first.resolve("tool"), "data\n");
        Path expected = executable(second, "tool");

        Optional<Path> found = new PathResolver(first + ":" + second).find("tool");

        assertThat(found).contains(expected);
    }

    @Test
    void find_nothingMatches_returnsEmpty() throws IOException {
        Path first = tempDir.resolve("first");
        Files.createDirectories(first);
        Files.writeString(first.resolve("tool"), "data\n");
        Files.createDirectories(first.resolve("other"));

        assertThat(new PathResolver(first.toString()).find("tool")).isEmpty();
        assertThat(new PathResolver(first.toString()).find("other")).isEmpty();
        assertThat(new PathResolver(first.toString()).find("missing")).isEmpty();
    }

    @Test
    void find_emptyEntryInNonEmptyPath_resolvesAgainstFilesystemRoot() throws IOException {
        requireHostShell();
        Path other = tempDir.resolve("other");
        Files.createDirectories(other);

        Optional<Path> found = new PathResolver(":" + other).find("bin/sh");

        assertThat(found).contains(Path.of("/bin/sh"));
    }

    @Test
    void find_emptyEntryBetweenDirs_resolvesAgainstFilesystemRoot() throws IOException {
        requireHostShell();
        Path a = tempDir.resolve("a");
        Path b = tempDir.resolve("b");
        Files.createDirectories(a);
        Files.createDirectories(b);

        Optional<Path> found = new PathResolver(a + "::" + b).find("bin/sh");

        assertThat(found).contains(Path.of("/bin/sh"));
    }

    @Test
    void find_trailingEmptyEntries_areDiscardedLikeStringSplit() throws IOException {
        requireHostShell();
        Path other = tempDir.resolve("other");
        Files.createDirectories(other);

        assertThat(new PathResolver(other + ":").find("bin/sh")).isEmpty();
        assertThat(new PathResolver(other + "::").find("bin/sh")).isEmpty();
    }

    @Test
    void find_pathOfOnlySeparators_hasNoEntries() {
        requireHostShell();
        assertThat(new PathResolver(":").find("bin/sh")).isEmpty();
        assertThat(new PathResolver("::").find("bin/sh")).isEmpty();
    }

    @Test
    void find_nameContainingSlash_isJoinedToPathDir() throws IOException {
        Path root = tempDir.resolve("root");
        Path expected = executable(root.resolve("bin"), "sh");

        Optional<Path> found = new PathResolver(root.toString()).find("/bin/sh");

        assertThat(found).contains(expected);
    }

    @Test
    void find_candidateWithUnrepresentablePath_isNoMatchAndDoesNotThrow() throws IOException {
        Path first = tempDir.resolve("first");
        Path second = tempDir.resolve("second");
        // File maps the lone surrogate to '?', so these files look like matches to File.isFile().
        executable(first, "t?ol");
        executable(second, "t?ol");
        assertThat(new File(first.toFile(), "t\uD800ol").isFile()).isTrue();

        Optional<Path> found = new PathResolver(first + ":" + second).find("t\uD800ol");

        assertThat(found).isEmpty();
    }

    @Test
    void find_unrepresentableDirEntry_isSkippedAndLaterEntryIsFound() throws IOException {
        executable(tempDir.resolve("d?"), "tool");
        Path expected = executable(tempDir.resolve("second"), "tool");
        String badDir = tempDir + "/d\uD800";
        assertThat(new File(badDir, "tool").isFile()).isTrue();

        Optional<Path> found = new PathResolver(badDir + ":" + tempDir.resolve("second")).find("tool");

        assertThat(found).contains(expected);
    }

    @Test
    void find_executableSymlink_returnsLinkPathNotTarget() throws IOException {
        Path target = executable(tempDir.resolve("targets"), "real");
        Path bin = tempDir.resolve("bin");
        Files.createDirectories(bin);
        Path link = Files.createSymbolicLink(bin.resolve("tool"), target);

        Optional<Path> found = new PathResolver(bin.toString()).find("tool");

        assertThat(found).contains(link);
    }

    @Test
    void find_absoluteNameNotUnderAnyPathDir_returnsEmpty() {
        requireHostShell();
        Optional<Path> found = new PathResolver("/bin:/usr/bin").find("/bin/sh");

        assertThat(found).isEmpty();
    }
}
