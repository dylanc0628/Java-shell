# M1-E1 document: documentor

**Subtask:** M1-E1 E2E smoke through the start script (E1)
**Step:** document
**Result:** DONE. Doc comments, README and CHANGELOG only. No logic, test, or build file changed.

## Files changed
- `src/e2eTest/java/shell/support/InstalledShell.java` (doc comments only)
  - Class Javadoc: child env is cleared (`JAVA_HOME`, `PATH`, `HOME` only), stdin written on a daemon thread then closed,
    stdout and stderr drained concurrently as UTF-8, write errors ignored on purpose, timeout kills the process and
    throws `AssertionError`, post-kill wait bounded at 10 s, stateless so calls are thread-independent.
  - `Result` record: `@param` for all three components.
  - `run(stdin, workDir, helperBinDir, home)` and the timeout overload: `@param`, `@return`, `@throws` (including
    `AssertionError` and `IllegalStateException` for an unset `shell.installDir`).
  - `run(stdin, tempDir)`: documents that `bin`, `home` and `work` are created or reused.
- `README.md`: new "E2E tests and the launcher helper" subsection under "Test". Covers the single-class command,
  the env contract, stdin and timeout behavior, a usage example taken from `SmokeE2ETest`, and the helper-dir layout.
- `CHANGELOG.md`, Unreleased:
  - Added: the E2E smoke test (AC1) and the `InstalledShell` helper (AC2 behavior).

## Not changed (by choice)
- `docs/` still does not exist and was not created. M1-E1 adds no product feature; the same choice was made in M1-03,
  M1-04 and M1-05.
- Private helpers (`feed`, `drain`) have no Javadoc. They are not public, and the class Javadoc covers their behavior.
- The `java.io.UncheckedIOException` fully qualified name and the other analyzer advisories are code changes, so they
  were left alone.

## Verified (commands actually run)
- `./gradlew spotlessCheck checkstyleE2eTest compileE2eTestJava --console=plain`: BUILD SUCCESSFUL, exit 0.
- `./gradlew e2eTest --tests 'shell.SmokeE2ETest' --console=plain`: BUILD SUCCESSFUL in 9s. This is the single-class
  command added to the README. Tests were run by the orchestrator's tester flow only in the sense of the documented
  command; the documentor did not change any test.
- `javadoc -Xdoclint:all` on package `shell.support`: no warnings.
- Line length: no new line over 120 columns in the README or CHANGELOG.

## Discrepancies
- None between the docs and the code. The timeout message, the env names, the 20 s default, and the 10 s kill wait
  were checked against `InstalledShell.java`.

## Pre-existing, not touched
- `README.md` line 48 (`./gradlew integrationTest` row) is 130 columns; noted in M1-04 and M1-05 as well.
- `README.md` lines 153 and 173 are over 120 columns (project layout block and one earlier paragraph). Both predate
  this subtask.

## Open notes
- `.agents/SUBTASKS.md` shows as modified in git. That is the orchestrator's status update, not a documentor change.
- The `sleep 5` helper's orphaned grandchild is still a known advisory from the analyzer. The docs do not claim it
  is cleaned up.

## Simplicity notes
- none

## Install requests
- none
