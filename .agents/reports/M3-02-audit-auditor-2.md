# M3-02 · audit · auditor · attempt 2 (re-check)

**Result:** PASS. The blocking finding from attempt 1 is resolved. No new blocking findings; 4 new advisory findings, 6 carried over.

Subtask: M3-02 Extract `PathResolver` (`Risk: high`). Kind: change. Level: unit.
Re-check against the human decision of 2026-12-01: a candidate whose absolute path can't be converted to a `Path` is no match, and the search continues.

## Did
- Read PROJECT.md, STYLE.md, the stack profile, SUBTASKS.md#M3-02 (both human decisions), my attempt-1 report, red-tester-5, fix-developer-1, fix-tester-1 and analyze-analyzer-2.
- Reviewed the current `PathResolver.java`, `Main.java` (`git diff HEAD`), `PathResolverTest.java` and the `PathLookupIT.java` diff. Diffed the fixed `PathResolver` against the pre-fix copy kept in my attempt-1 harness. The only changes are the `toPath` helper, `flatMap(Optional::stream)`, the moved `findFirst`, and one comment.
- **New differential harness** (`diff2`): 59 PATH values (the attempt-1 set plus 14 entries with unrepresentable or non-ASCII **directory** parts, alone and followed by a valid entry) × 37 command names, plus `PATH == null`: **2,183 cases per locale**. The test tree was built with bash so the non-ASCII names are real bytes. Four implementations were compared:
  - `old`: the HEAD `findPath`, verbatim.
  - `new`: `new PathResolver(p).find(c).map(Object::toString).orElse(null)`, the current `Main.findPath` body.
  - `ref`: an oracle of the approved spec. It runs the old loop and returns the **old** `getAbsolutePath()` string, with two changes: `PATH=""` finds nothing, and a candidate whose string the JVM path encoding (`sun.jnu.encoding`) can't encode is no match and the search continues. So `new == ref` proves both the human decision and AC5 byte identity.
  - `mutant`: a plausible "simplification" that stops at the first `File` match: `.filter(..).findFirst().flatMap(toPath)`.
- **End to end:** compiled HEAD and the working-tree `shell.Main` into the scratchpad and ran both under `env -i` (C locale, ASCII path encoding) on two scenarios (E-A, E-B below).
- Checked bytecode (`javap`) to see whether the `Path` string round trip can change bytes on the target platforms.
- Every JVM ran with a normal, existing working directory and **no `-Duser.dir`** (per the orchestrator's rule). I did not touch the old `ud/U` probe. I ran no Gradle tasks and no project tests.

Harness: `/tmp/claude-1000/-home-dylanchilders-src-Java-shell/e9671820-fadb-4ca4-b7de-949776617050/scratchpad/diff2/src/difftest/Diff2.java`. Outputs are in `diff2/utf8.txt` and `diff2/ascii.txt` (the scratchpad may be cleared).

## Files changed
- none (the auditor is read-only). This report only.

## Commands run
```
cd <scratch>/diff2/tree && LANG=en_US.UTF-8 java -cp <scratch>/diff2/out difftest.Diff2 <tree>
  → jnu=UTF-8 total=2183 oldVsNew=74 (approvedEmptyPath=5 approvedUnrepresentable=69 unexplained=0)
    newVsRef=0 newThrows=0 newBadResult=0 stopAtFirstMutantDiffers=32
cd <scratch>/diff2/tree && env -i /usr/bin/java -cp <scratch>/diff2/out difftest.Diff2 <tree>
  → jnu=ANSI_X3.4-1968 total=2183 oldVsNew=208 (approvedEmptyPath=5 approvedUnrepresentable=203 unexplained=0)
    newVsRef=0 newThrows=0 newBadResult=0 stopAtFirstMutantDiffers=48
  (both locales) unit-test scenario: new=empty mutant=empty;  IT scenario (C locale): new=empty mutant=empty
  short-circuit probe (same pipeline shape): visited=3 of 4 entries, so the entry after the match is never visited

E-A  env -i PATH=<bin holding executable "t?ol" that prints DECOY-QMARK-RAN>, stdin "type téol\ntéol\necho alive\nexit\n"
  old → "$ t?ol is <bin>/t?ol\n$ DECOY-QMARK-RAN\n$ alive\n$ "   exit 0
  cur → "$ t?ol: not found\n$ t?ol: command not found\n$ alive\n$ "   exit 0, stderr empty (no crash, decoy not run)
E-B  env -i PATH=<T>/d<0xC3 0xA9>:<T>/d2  (<T>/d??/tool = decoy, <T>/dé/tool prints REAL-DE, <T>/d??/dqqonly = decoy only)
     stdin "type tool\ntool\ntype dqqonly\ndqqonly\necho alive\nexit\n"
  old → "tool is <T>/d??/tool", runs REAL-DE, "dqqonly is <T>/d??/dqqonly", "dqqonly: failed to execute", alive, exit 0
  cur → "tool is <T>/d2/tool",  runs REAL-DE, "dqqonly: not found",          "dqqonly: command not found", alive, exit 0
javap -c -p --module java.base sun.nio.fs.UnixPath  → toString() = fs.normalizeJavaPath(Util.toString(path))
```

## Re-check of the attempt-1 blocking finding: **resolved**
| Question from the orchestrator | Result | Evidence |
|---|---|---|
| Can `PathResolver.find` still throw `InvalidPathException`? | **No.** | On Unix, `Path.of(String)` throws only `InvalidPathException`, for a NUL character or an unencodable character. `toPath` catches exactly that and nothing broader (`PathResolver.java:35-40`). NUL candidates never reach it, because `File.isFile()` is false for an invalid `File`. The harness found `newThrows=0` in both locales, including NUL, lone-surrogate, `é` and U+FFFD names and directory entries. |
| Can `Main` still crash on it? | **No.** | `grep` finds no other `Path.of`/`Paths.get`/`toPath()` in `src/main`. `Main` reaches NIO only through `findPath` → `find`. `ProcessBuilder` and `cd` use `java.io.File`, which never throws `InvalidPathException`. E-A: exit 0, empty stderr, and the shell keeps reading input. |
| Can the `?`-substituted `File` match be **returned**? | **No.** | Every non-empty result is encodable in the path encoding, so it names exactly the file that `File` checked. The returned path is also a regular executable file through NIO (`newBadResult=0`). `File` substitutes `?` only for strings that NIO refuses to encode; both use `sun.jnu.encoding`, so the two sets agree. |
| Can it be **executed**? | **No.** | If the command name itself is unrepresentable, every candidate contains it, so the gate always fails and `Main` never calls `ProcessBuilder` (E-A: `command not found`, decoy not run). If only a PATH **directory** is unrepresentable, execution still goes by name through the JDK's own search over the raw PATH bytes, which never contain the substituted `?`. The gate now passes in a **subset** of the cases where it passed before, and the binary that runs when it passes is the same as before (E-B: REAL-DE in both, and `dqqonly` now runs nothing). |
| Does the search continue (human decision)? | **Yes, in the code.** | `new == ref` in all 2,183 × 2 cases. Example (both locales): `PATH=<T>/d\uD800:<T>/d2`, `find("tool")` → `<T>/d2/tool`. Old returned `<T>/d\uD800/tool`, which `File` had checked as `d?/tool`, a different file. The **tests don't pin it**, though; see advisory N1. |
| Anything else changed (order, checks, split, byte identity)? | **No.** | The split (`SEPARATOR.splitAsStream`) and the filter (`isFile() && canExecute()`, same order) are untouched. The stream is sequential and ordered, `flatMap` keeps encounter order, and `findFirst` short-circuits (JDK ≥ 10; the probe shows the entry after the match is never visited). `new == ref` with `ref` returning the **old** byte string, so AC5 byte identity holds for every representable result. The only old-vs-new differences are the 5 approved `PATH=""` cases and the old `?`-substituted results (69 under UTF-8, 203 under ASCII); 0 are unexplained. No new file-system access: `Path.of` is pure and runs only after the filter. |

## Findings

| severity | category | file:line | issue | recommendation |
|---|---|---|---|---|
| resolved (was blocking) | Failure modes / spec | `src/main/java/shell/PathResolver.java:30-40` | Attempt-1 crash: an unchecked `InvalidPathException` from `Path.of` could escape `find` and kill the shell. Fixed per the human decision; see the re-check table. | none |
| resolved (was advisory A2) | Input handling | `src/main/java/shell/Main.java:72` | Under a non-UTF-8 path encoding, typing `téol` used to execute the file `t?ol`. The gate now fails for any unrepresentable name, so nothing is executed (E-A). | none |
| resolved (was advisory A4) | Quality | `src/main/java/shell/PathResolver.java:27` | A why-comment for keeping `java.io.File` was added. One wording nit remains; see N5. | none |
| **advisory (N1), recommended before the approval gate** | Tests / spec proof | `src/test/java/shell/PathResolverTest.java:138-149`; `src/integrationTest/java/shell/PathLookupIT.java:248-257` | **The "search continues" part of the human decision is not pinned.** Both new tests use an unrepresentable **command name**, so every candidate is unrepresentable and "continue" and "stop at the first `File` match" give the same result. The stop-at-first mutant (`.filter(..).findFirst().flatMap(toPath)`) passes both tests (harness: unit scenario mutant=empty, IT scenario mutant=empty), yet it violates the human decision in 32 (UTF-8) / 48 (ASCII) harness cases. It's also a likely future "simplification" under the developer's Ponytail full ladder. red-tester-5 says the current test shows continuation; it doesn't. My own attempt-1 suggestion (find a *different* name `tool` with the same resolver) had the same gap. The code itself is correct, which is why this is advisory. | Tester: add missing test 1 below (unrepresentable **directory** entry followed by a valid one, same command name). It's already green with the current code, fails on the pre-fix code (throws) and on the mutant (empty), and doesn't depend on the locale. No source change and no re-audit needed. |
| advisory (N2) | Tests / vacuous pass | `src/test/java/shell/PathResolverTest.java:142-148` | The test never checks that `File` actually matches the `t?ol` candidate. If a future JDK stopped substituting `?` (or the file setup silently failed), `isFile()` would be false and `isEmpty()` would pass **without exercising the `catch`**. The same gap would affect missing test 1. | Tester: add a precondition, e.g. `assertThat(new File(first.toFile(), "t\uD800ol").isFile()).isTrue()`, so a vacuous pass becomes a visible failure. |
| advisory (N3) | Tests / platform portability (macOS) | `src/integrationTest/java/shell/PathLookupIT.java:248-257` | The expected `"$ t?ol: not found…"` depends on the child JVM using an ASCII path **and** stdout encoding, which a cleared env gives only on Linux. On macOS `sun.jnu.encoding` is always UTF-8, and the JDK uses UTF-8 as the native encoding when `LANG`/`LC_ALL`/`LC_CTYPE` are unset. So the child would print `téol: not found` (`téol` is simply absent there) and the test would **fail on a target platform** (PROJECT.md: Linux and macOS). I can't verify this on this Linux host; the expectation comes from the JDK's macOS locale handling. | Tester: `@EnabledOnOs(OS.LINUX)` plus a one-line why-comment. The locale-independent unit test (lone surrogate) already covers macOS. |
| advisory (N4) | Quality / comments | `src/main/java/shell/PathResolver.java:35-40` | `toPath` silently turns an exception into "no match". Attempt 1 recommended a one-line why-comment, and none was added. A reader can't tell that `File` substitutes `?` and may have matched a **different** file, so the swallow looks like a bug rather than a safety rule. | Documentor (doc comment on `toPath`): "File maps unencodable characters to '?', so its match may be a different file; skip it and keep searching (human decision 2026-12-01)." |
| advisory (N5) | Quality / comment accuracy | `src/main/java/shell/PathResolver.java:27` | "nothing is normalized" is imprecise: `File` does collapse `//` and trailing `/`, which the ITs pin. The comment also leaves out the more important reason for keeping `File`: `Path.resolve("/bin/sh")` discards the directory, which would break the AC4 slash-name pin. | Documentor or developer: e.g. "File is kept for joining: an empty entry gives '/cmd' and an absolute cmd is appended to the dir; Path.resolve would do neither." |
| advisory (carried A3, extended) | Docs / API contract | `src/main/java/shell/PathResolver.java:9,16,20` | `@param`/`@return` are still missing (`-Xdoclint:all`). The Javadoc should now also state the skip rule: the result is the first match whose path the platform can represent, so it can differ from the first `File` match. It should also cover the contract items listed in attempt 1 (null/`""` → empty, empty entry → `/`, slash names joined, relative entries resolved against the JVM start dir, not normalized). | Documentor step. |
| advisory (carried A1, new facet) | Design / check-use mismatch (pre-existing, not made worse) | `src/main/java/shell/Main.java:72-78` | `type` and exec can still pick different binaries, because exec goes by name through the JDK's search. A new instance: a PATH entry with non-ASCII bytes under the C locale (E-B). `type tool` now prints `<T>/d2/tool` (old: `<T>/d??/tool`), while `tool` runs `<T>/dé/tool` in both versions. It's not worse: what executes is unchanged, and the old output was wrong too. | Planner: M3-08 `Executor` or M4-06 should execute the resolved absolute path. That also aligns this case. Not M3-02's job. |
| advisory (carried A5) | Tests (host dependence) | `src/test/java/shell/PathResolverTest.java:48,92,102,114,123`; `src/integrationTest/java/shell/PathLookupIT.java:201,209` | The negative `/bin/sh`-probe tests would still pass vacuously on a host without an executable `/bin/sh`. Not addressed (red-tester-5: out of that step's scope). | Tester: precondition assertions, as in attempt 1. |
| advisory (carried A6) | API (minor, unchanged) | `src/main/java/shell/PathResolver.java:21-28` | `find(null)`: empty for a null/`""` PATH, otherwise an NPE from `new File(dir, null)`. Unchanged; unreachable from `Main`. | No action in M3-02. |
| informational (carried A7, extended) | AC5 caveat | `src/main/java/shell/PathResolver.java:37` | Byte identity can only break through JVM options: `-Duser.dir` with redundant slashes (unsupported; it crashed the JVM in attempt 1), or `-Djdk.nio.path.useNormalizationFormD=true` on macOS. `UnixPath.toString()` passes through `fs.normalizeJavaPath`, which does nothing on Linux, and on macOS (JDK 20+) only applies NFC when that property is set. With default settings, both platforms keep the bytes. | None. Recorded so nobody rediscovers it. |

### Checked and found OK (no finding)
- **Scope of the fix:** only `PathResolver.java` changed in source, compared with the pre-fix copy. `Main.java` is unchanged since attempt 1. No new imports beyond `InvalidPathException`. The `catch` is narrow (not `RuntimeException`/`Exception`), and the analyzer re-check is clean.
- **Under a UTF-8 path encoding, representable non-ASCII directories still work:** `PATH=<T>/dé:<T>/d2`, `find("tool")` → `<T>/dé/tool`, the same as old. Only genuinely unencodable candidates (lone surrogates under UTF-8; anything non-ASCII under the C locale) are skipped.
- **The new tests discriminate what they claim:** the unit test fails on the pre-fix code (`InvalidPathException`, red-tester-5) and passes on the fix. The IT fails on the pre-fix code (exit 1, red-tester-5 and my attempt-1 repro), and its exact stdout match plus empty stderr and exit 0 reject both the crash and the old HEAD behavior (decoy found and run; E-A old output). `find_executableSymlink_returnsLinkPathNotTarget` pins AC5 against a future `toRealPath()` (attempt-1 missing test 3, first part).
- **No new TOCTOU or resource concerns:** the conversion happens after the file-system checks and does no I/O. Nothing opened, nothing to close. `PathResolver` is still immutable.
- **Approved `PATH=""` change** is still the only other difference (5 cases per locale) and stays pinned.

## Missing tests to add (for the tester)
1. **(advisory N1, recommended before approval)** Unit, locale-independent: `find_unrepresentableDirEntry_isSkippedAndLaterEntryIsFound`.
   - Arrange: `executable(tempDir.resolve("d?"), "tool")` (decoy), `Path expected = executable(tempDir.resolve("second"), "tool")`.
   - Precondition: `assertThat(new File(tempDir + "/d\uD800", "tool").isFile()).isTrue()`.
   - Act: `new PathResolver(tempDir + "/d\uD800" + ":" + tempDir.resolve("second")).find("tool")`.
   - Assert: `contains(expected)`.
   - It's green now. It throws `InvalidPathException` on the pre-fix code, returns empty under the stop-at-first mutant, and returned `<tmp>/d\uD800/tool` (the wrong file) under HEAD `findPath`. All three were confirmed with the harness case `PATH=<T>/d\uD800:<T>/d2 cmd=tool`.
2. (advisory N2) Add the `File`-matches precondition to `find_candidateWithUnrepresentablePath_isNoMatchAndDoesNotThrow`.
3. (advisory N3) Restrict `lookup_nameUnrepresentableInPathEncoding_isNotFoundAndShellKeepsRunning` to Linux (`@EnabledOnOs(OS.LINUX)`) with a why-comment.
4. (carried, advisory) From attempt 1, still open:
   - `PATH=""` execution IT: `bin/sh\nexit\n` → `"$ bin/sh: command not found\n$ "`.
   - Precondition guards on the `/bin/sh` probes.
   - A dangling symlink skipped with a later dir winning.
   - A symlinked PATH dir kept in the result.

## Simplicity notes (Ponytail)
- Off for the auditor. The fix is minimal: one small helper, no dependency. The `File` → `Path` → `String` round trip in `Main.findPath` (analyzer's advisory) goes away once M3-06/M3-08 consume `Optional<Path>` directly.

## Assumptions
- I treated "the tests don't pin a clause the code implements correctly" (N1) as **advisory**: the auditor rules reserve blocking for correctness, safety, security or a spec violation, and the code meets the human decision. I still recommend adding test 1 before the 🛑 approval gate, because the gap is cheap to close and the mutant is a likely refactor.
- N3 (macOS) and the macOS part of the informational caveat come from the JDK's macOS-specific locale and path handling, which I can't run on this Linux host.
- I didn't re-run Gradle. The per-change results (unit 45/45, integration 68/68) are taken from fix-tester-1.

## Out of scope / follow-ups
- A1 check/use divergence: planner, for M3-08 or M4-06 (now also covers non-ASCII PATH entries under a non-UTF-8 locale).
- The `PathLookupIT` class Javadoc (line 20) still says the expectations "pin the current behavior, not a specification". It now also pins two approved changes (`PATH=""`, unrepresentable names). Documentor.
- SUBTASKS.md bookkeeping: the M3-02 body says `Status: pending` while the index says `audit`. M2-05 still has only AC4 ticked (noted in attempt 1). Orchestrator.

## Verdict
**PASS.** The attempt-1 blocking finding is resolved:
- `PathResolver` and `Main` can no longer crash on `InvalidPathException`.
- A `?`-substituted `File` match is never returned or executed.
- The search continues past unrepresentable candidates, as the human decided.
- Order, checks, split semantics and AC5 byte identity are unchanged. Proven by 2 × 2,183 differential cases against an oracle of the approved spec (0 unexplained differences, 0 exceptions) and by end-to-end runs of the real shell.

No blocking findings remain. Advisory N1 (the "search continues" clause is unpinned) should go to the tester before approval.

## Hand-off
Next: orchestrator → (recommended) `tester` adds missing tests 1–3 (test-only; expected to be already green with the current code; no developer or re-audit loop unless source changes) → 🛑 approval gate (mention N1/N3 and carried A1) → `documentor` (N4, N5, A3, PathLookupIT Javadoc) → regression.
