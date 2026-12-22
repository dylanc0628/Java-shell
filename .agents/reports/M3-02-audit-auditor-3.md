# M3-02 · audit · auditor · attempt 3 (re-check of the rework after audit 2)

**Verdict:** PASS. No blocking findings. The rework changes no behavior and closes the audit-2 advisories N1, N2, N3, N4, N5, A3 and A5.

Scope: only code touched since audit 2. That is the `Main.findPath` removal, the test guards and new tests, and the Javadoc. Read: INVARIANTS.md (no entries), my audit-2 report, the analyzer-3 verdict (PASS, 0 blocking), `git diff HEAD` for `Main.java` and `PathLookupIT.java`, and the current `PathResolver.java` and `PathResolverTest.java`. I ran no probes, started no JVMs and ran no Gradle tasks. Reading the code was enough to decide.

## 1. `Main.findPath` removal: behavior unchanged, no caller missed
- `type` (`Main.java:40-44`): `arg + find(arg).map(p -> " is " + p).orElse(": not found")` prints the same string as the old `arg + " is " + path` / `arg + ": not found"`. `Path.toString()` is the string that audit 2 proved byte-identical (AC5), the same as the old `findPath` body, `.map(Object::toString)`.
- Exec gate (`Main.java:71-73`): `.isPresent()` is the same as the old `path != null`. `PATH` is still read through `System.getenv` on every command, as before. `ProcessBuilder` still gets `arguments` unchanged.
- Callers: `grep` finds no `findPath` in `src/` (main, test, integrationTest). The only mentions left are in CHANGELOG (historical, plus line 96, which documents the removal) and `.agents/`. `Main` is an application entry class, not a library API, and the removal fits "Extract `PathResolver`" and the Notes. No human decision is needed.

## 2. Test guards: no vacuous passes
- `requireHostShell()` (unit `:27-35`, IT `:47-56`) uses AssertJ **assertions**, not `Assumptions`. A host without `/bin/sh` **fails** the test instead of skipping or passing it. On a normal Linux host the guard passes, so every guarded negative test (`find_emptyPath_returnsEmpty`, trailing/separator-only, `find_absoluteNameNotUnderAnyPathDir`, IT `:194`, `:226`, `:235`) now catches the mutant it is meant to catch: the old `PATH=""` → `/` behavior, or a `Path.resolve` / "use name as given" implementation. Carried **A5 resolved**.
- New `PATH=""` exec IT (`:235-242`): under the old behavior the gate passes and `ProcessBuilder("bin/sh")` runs relative to the temp cwd, so stdout cannot be `bin/sh: command not found`. Exact stdout match plus exit 0: the test discriminates.
- N2 is resolved: `PathResolverTest.java:161` asserts the `File` match precondition, so the `catch` is really exercised.
- N1 is resolved: `find_unrepresentableDirEntry_isSkippedAndLaterEntryIsFound` (`:168-178`) has a `File` precondition at `:173`. It fails under the stop-at-first mutant (empty) and under the pre-fix code (throws), and the lone surrogate makes it locale-independent.
- N3 is resolved: `@EnabledOnOs(OS.LINUX)` on the C-locale IT (`:277`), and `ShellProcess` clears the child env (`ShellProcess.java:77`).

## 3. Javadoc accuracy
`PathResolver` class doc (`:9-34`) matches the code and both human decisions: null/`""` → empty, `String.split` semantics, empty entry → `/`, slash names joined, relative entries resolved against `user.dir`, no normalization except File's slash collapsing, unrepresentable candidates skipped and the search continuing, immutability. The `toPath` and `File` why-comments (`:72-74`, `:82-84`) are accurate. **N4, N5 and A3 resolved.** Two small inaccuracies remain (R1, R2).

## Findings
| ID | severity | file:line | issue | fix |
|---|---|---|---|---|
| R1 | advisory | `src/main/java/shell/PathResolver.java:62-64` | `@throws NullPointerException if command is null and the PATH value is non-empty` is wrong for separator-only values (`":"`, `"::"`). They give no entries, so `find(null)` returns empty instead of throwing. | Reword: "...and the `PATH` value has at least one entry". Or drop the clause and just say `command` must be non-null. |
| R2 | advisory | `src/integrationTest/java/shell/PathLookupIT.java:21-24` | The class Javadoc says the unrepresentable-candidate change, "skipped, so the search continues", is pinned "here". The IT uses one directory, so it pins only the skip. Continuation is pinned by `PathResolverTest.find_unrepresentableDirEntry_isSkippedAndLaterEntryIsFound`. | Say "is skipped (the search continuing is pinned in `PathResolverTest`)". |
| A1 | advisory (carried) | `Main.java:71-78` | The check/use divergence is unchanged. | Planner, M3-08 / M4-06. |
| A6 | advisory (carried) | `PathResolver.java:66` | `find(null)` behavior. It is now documented, apart from R1. | None in M3-02. |
| A7 | informational (carried) | — | AC5 caveat, JVM options only. | None. |

## Missing tests
- None blocking. Carried from audit 1, optional: a dangling symlink skipped with a later dir winning, and a symlinked `PATH` dir kept in the result.

## Decisions for the human
- None.

## Hand-off
Orchestrator → 🛑 approval gate. R1 and R2 are one-line doc fixes. They can go to the documentor or developer before regression, or be left as advisory.
