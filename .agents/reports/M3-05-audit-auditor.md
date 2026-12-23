# M3-05 · audit · auditor · attempt 1

**Result:** BLOCK

## Did
- Audited `CdCommand.java`, `Main.java`, `CdCommandTest.java`, and `CdIT.java` against M3-05 ACs, `.agents/INVARIANTS.md`, and `java.io.File` vs. `java.nio.file.Path` failure modes.
- Verified `state.currentDir()` wiring in `Main` (`ProcessBuilder.directory` and `pwd`), `~` / `~/` / `~x` resolution against `state.env("HOME")`, AC4 `HOME`-absent preservation, and all invariants.

## Files changed
- `.agents/reports/M3-05-audit-auditor.md`: audit checkpoint report

## Findings / diagnosis
| ID | Severity | Location | Issue | Fix |
|---|---|---|---|---|
| AUD-01 | blocking | `src/main/java/shell/command/CdCommand.java:57` | Migrating from `java.io.File` to `Path.resolve(String)` introduced an unapproved crash: NUL bytes (`\0`), unpaired surrogates, or non-ASCII paths under `LC_ALL=C` (`US-ASCII` `sun.jnu.encoding`) in `<arg>` or `HOME` throw uncaught `InvalidPathException` and terminate `Main`, whereas `File.isDirectory()` previously returned `false` and printed `No such file or directory`. | Move `state.currentDir().resolve(target)` inside `try`, catch `InvalidPathException` to print `"cd: " + target + ": No such file or directory\n"` to `io.out()` with `state.currentDir()` unchanged (`NullPointerException` when `target == null` for AC4 still propagates), and update the `@throws` Javadoc. |
| AUD-02 | advisory | `src/test/java/shell/command/CdCommandTest.java:57` | Unit tests cover a symlink to a directory, but omit dangling symlinks, symlinks to regular files, `HOME` as a symlink / bare `"~/"`, and non-existent parent segments before `..` (`"nosuch/.."`). | Add boundary unit tests as time permits (see Missing tests). |

## Missing tests
- **Required (AUD-01):** `CdCommandTest` test(s) passing an invalid path string (e.g., `"bad\0dir"` and `"~/bad\0dir"` with `HOME` set) asserting `"cd: <expanded>: No such file or directory\n"` on `io.out()`, empty `io.err()`, and `state.currentDir()` unchanged.
- **Advisory:** `CdCommandTest` cases for a dangling symlink and a symlink to a regular file (both print `No such file or directory` and keep `currentDir`).
- **Advisory:** `CdCommandTest` cases for `"nosuch/.."` (guards against accidental lexical `Path.normalize()` before filesystem check) and `"~/"` with `HOME` pointing to a symlinked directory.

## Hand-off
Next: developer — fix `AUD-01` in `CdCommand.java`, then tester adds the `InvalidPathException` unit test and verifies.
