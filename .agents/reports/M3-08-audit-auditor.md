# M3-08 · audit · auditor · attempt 1

**Result:** PASS

## Did
- Audited `Executor`, `shell/exec/package-info.java`, `ShellState`, and `Main` against AC0, AC0b, AC1–AC9, approved spec revisions Q1–Q5, and `.agents/INVARIANTS.md`.
- Reviewed `ProcessBuilder` lifecycle, `PATH` single-lookup guarantee (`PathResolver` → `argv[0]`), child environment isolation, TOCTOU/`IOException` handling, and `InterruptedException` flag restoration.
- Audited `ExecutorTest`, `ExecutorIT`, and the 5 AC0b→AC8 pins in `PathLookupIT` (plus characterize evidence) for non-vacuity and boundary coverage.

## Files changed
- none (audit report only)

## Findings / diagnosis
| ID | Severity | Location | Issue | Fix |
|---|---|---|---|---|
| A1 | advisory | `src/main/java/shell/exec/Executor.java:33` | Constructor documents `builtins` as non-null without fail-fast validation (defers `NullPointerException` until `execute`). | Call `Objects.requireNonNull(builtins)` in `Executor(Builtins)` and document `@throws NullPointerException`. |
| A2 | advisory | `src/test/java/shell/ShellStateTest.java:36` | New public `ShellState.env()` method has no direct unit test for defensive-copy isolation or `UnsupportedOperationException` on mutation. | Add a unit test exercising `state.env()` contents, caller-map mutation isolation, and unmodifiability. |
| A3 | advisory | `src/test/java/shell/exec/ExecutorTest.java:25` | Builtin unit test uses an empty `PATH` and `echo` (which ignores `state`), not testing builtin precedence over a same-named `PATH` executable or `state` forwarding in isolation. | Add a test where a builtin name also exists on `state`'s `PATH` (or mutates/reads `state`). |

## Missing tests
- `ShellStateTest`: assert `state.env()` reflects the initial snapshot after caller-map mutation and throws `UnsupportedOperationException` on `put`/`clear`.
- `ExecutorTest`: verify a builtin (e.g., `pwd` or `echo`) takes precedence and receives `state` even when an executable of the same name exists in `state`'s `PATH`.
- `ExecutorIT`: pass an unnormalized `PATH` entry (e.g., `binDir + "/./"`) in the AC9 `$0`-vs-`type` test to guard against accidental path normalization in `Executor` (M3-02 AC5).
