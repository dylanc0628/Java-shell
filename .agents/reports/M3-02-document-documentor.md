# M3-02 · document · documentor

Subtask: M3-02 Extract `PathResolver` (`Risk: high`). Kind: change. Level: unit.
Context: the human sent M3-02 back from the approval gate with "fix the Javadoc". Doc comments and comments only; no code change.

## Result
PASS. The doc build (`./gradlew spotlessCheck checkstyleMain checkstyleIntegrationTest compileJava javadoc`) exits 0. The three javadoc warnings it prints are in `Main.java` (see Out of scope), not in the files this step edited.

## Files changed
- `src/main/java/shell/PathResolver.java`: comments and Javadoc only. Code lines are unchanged.
  - Class Javadoc: the pinned contract as a list: null/empty PATH finds nothing; `String.split`-style entry splitting (empty entries kept, trailing dropped); empty entry resolves against `/`; slash names joined to each entry (with the `/usr/bin/bin/sh` example from the code path); relative entries resolve against the JVM start directory (`user.dir`), not the shell's `cd` directory; first regular executable file wins; result is absolute, not normalized or canonicalized (`.`, `..`, symlinks kept; repeated and trailing separators collapsed as `File` does); callers must not call `normalize()` or `toRealPath()`; a candidate that can't be a `Path` is skipped and the search continues. Thread-safety: immutable. Cost: up to two checks per entry, stopping at the first match.
  - Constructor: `@param pathValue` (entries separated by `File.pathSeparator`, `null` for unset). States that the value is stored as given and not re-read.
  - `find`: `@param command` (must be non-null; slash names joined), `@return` (match, or empty for no match or null/empty PATH), `@throws NullPointerException` (only when command is null and PATH is non-empty; the PATH null/empty check runs first). Stops at the first match.
  - N5 (`//` comment on the `java.io.File` line): now states the two reasons. `Path.resolve` would keep an empty entry relative (`command`, not `/command`), and it would discard the directory for an absolute name (`/bin/sh` under `/usr/bin` becomes `/bin/sh`). `File` appends it instead.
  - N4 (`//` comment on `toPath`): explains that `File` replaces unencodable characters with `?`, so its match may name a different file. The candidate is skipped and the search continues (human decision, 2026-12-01). `Path.of` does no I/O.
- `src/integrationTest/java/shell/PathLookupIT.java`: class Javadoc only. It now says that most expectations pin pre-existing behavior, and that two approved changes are pinned too: `PATH=""` finds nothing (old code searched `/`), and unrepresentable names are skipped (old code matched a `?`-substituted file). The rest of the paragraph (empty entries in a non-empty PATH, `suspected-bug` slash names, M4-06) is kept.
- `CHANGELOG.md`: one bullet under `Unreleased` > `Changed`. It covers the extraction, removal of `Main.findPath` and its `StringSplitter` suppression, and the two approved behavior changes.

## Not changed
- `docs/`: does not exist in this repo. No module page was created. The subtask adds no user-visible feature, and the Phase 3 wrap-up will decide whether `docs/` is created.
- `README.md`: no change in this step (wrap-up).
- No test code, no source code, no build config.

## Verification
```
./gradlew spotlessCheck checkstyleMain checkstyleIntegrationTest compileJava javadoc
  → BUILD SUCCESSFUL (exit 0)
  → javadoc: 3 warnings, all in src/main/java/shell/Main.java:13,13,16 ("no comment" / default constructor on the public class and main)
  → no lines over 120 columns in the two edited files
```

## Out of scope
- `Main.java` javadoc warnings: `Main` (class, default constructor, `main`) has no doc comment. This is pre-existing and was not part of M3-02's doc surface (the `findPath` removal does not add a public symbol). M3-09 rewrites `Main` as the thin entry point. Flagging it for the orchestrator to decide whether to document it now or at M3-09.
- The N1–N3 test gaps (unpinned "search continues" clause, `File`-matches precondition, macOS locale expectation on `lookup_nameUnrepresentableInPathEncoding_isNotFoundAndShellKeepsRunning`) belong to the tester and are not documentation issues. The auditor recommended adding them before the approval gate.
- The stale `TODO`/`@SuppressWarnings` text in the CHANGELOG "Changed" section about `Main.findPath` is left as historical; the new bullet notes its removal.

## Simplicity notes (Ponytail)
- Off for the documentor. No simplification applied to docs.

## Assumptions
- "Repeated and trailing separators are collapsed as `File` does" is taken from `PathLookupIT.lookup_entryWithTrailingAndDoubleSlashes_typePrintsNormalizedPath` and the `File` constructor. The class Javadoc says "not normalized" for `.`/`..`/symlinks, which the ITs pin (`lookup_entryWithDotSegment_typePrintsDotSegmentUnnormalized`).
- The `/usr/bin/bin/sh` example in the class Javadoc follows the `File` join rule (`parent + child` when the child starts with `/`). It is illustrative and is not pinned by a test.
- `user.dir` as the "JVM start directory" follows the JDK behavior that `File.getAbsolutePath` uses the startup value. Verified by `lookup_relativePathEntry_typePrintsEntryResolvedAgainstWorkingDirectory`.

## Follow-up: README suppression list (orchestrator request)

Subtask: M3-02 Extract `PathResolver`
Step: document (README fix)
Status: done

### Change
- `README.md`, "Suppression convention" section, bullet "Current suppressions" (about line 148). Only this bullet was edited.
- Removed: `StringSplitter` and `findPath` in `shell.Main` (removed by M3-02), and the Checkstyle `NeedBraces` / `MultipleVariableDeclarations` entries on `shell.Main.tokenize` (removed by M3-01; `tokenize` now lives in `shell.parse.Tokenizer` with no suppressions).
- Now lists: `DefaultCharset` on `shell.Main.main` (with its `TODO(M3)` comment), and `UnusedVariable` on the stderr drain in `MainProcessIT`. States that there are no Checkstyle suppressions.

### Verification (grep over `src/`)
- `grep -rn "SuppressWarnings\|suppress" src/` returns exactly two annotations: `src/main/java/shell/Main.java:15` (`DefaultCharset`) and `src/integrationTest/java/shell/MainProcessIT.java:27` (`UnusedVariable`).
- `grep -rn "checkstyle:" src/` returns nothing.
- `grep -rn "StringSplitter\|findPath" src/` returns nothing.

### Not changed (outside the requested passage)
- The convention paragraph above the list still says "The M3 milestone (the split of `Main`) removes the existing suppressions." That is still accurate for the remaining `DefaultCharset` suppression, so it was left as is.

### Build
- No code changed. No build or test run was needed for a README edit.
