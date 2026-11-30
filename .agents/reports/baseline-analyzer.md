# baseline · analyze · analyzer · attempt 1

**Result:** DONE (baseline; all findings advisory for the project. Blocking-class noted per finding for future subtasks.)

## Did
- Ran the one available compiler lint pass on the whole project (`src/Main.java` is the only source file).
- Manual review of `src/Main.java` against `.agents/STYLE.md` and common bug patterns.
- Ponytail review (review only, advisory). The Ponytail skill is not in this session's skill list, so I did it by hand.
- Error Prone, Checkstyle, Spotless: **not yet available; introduced with the Gradle subtask.** No install attempted (not approved).

## Files changed
- None (analyzer is report-only). Report written to `/home/dylanchilders/src/Java-shell/.agents/reports/baseline-analyzer.md`.

## Commands run
```
javac -Xlint:all -Werror -d /tmp/claude-1000/-home-dylanchilders-src-Java-shell/234626fd-2869-4479-9444-7108f5aef59e/scratchpad/analyzer-out src/Main.java  →  exit 0, no warnings (javac 25.0.5)
grep -rn "TODO\|FIXME" src                 →  3 hits (Main.java:9-11)
grep -n "[[:space:]]$" src/Main.java      →  3 hits (lines 24, 37, 59)
git check-ignore -v src/Main.class        →  ignored by .gitignore (*.class), but the file exists in the source tree
```

## Summary by tool and severity
| Tool | Blocking-class | Advisory | Notes |
|---|---|---|---|
| `javac -Xlint:all -Werror` | 0 | 0 | PASS |
| Error Prone | n/a | n/a | not yet available (Gradle subtask) |
| Checkstyle | n/a | n/a | not yet available (Gradle subtask) |
| Spotless (palantir) | n/a | n/a | not yet available (Gradle subtask) |
| Manual review vs STYLE.md | 6 | 13 | see table |
| Ponytail (review only) | 0 | 4 | advisory |

## Findings / diagnosis
Severity: **B** = blocking-class (would block if a subtask introduced it), **A** = advisory. All baseline findings are advisory for the project.

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| B | manual (bug) | src/Main.java:22,25 | Validate input at the command boundary (STYLE) | Blank or whitespace-only line: `tokenize` returns an empty list and `arguments.get(0)` throws `IndexOutOfBoundsException`. Crashes the shell. | Skip empty argument lists before the switch. Covered by the planned robustness subtask. |
| B | manual (bug) | src/Main.java:22 | Validate input at the command boundary (STYLE) | `scanner.nextLine()` throws `NoSuchElementException` on EOF (Ctrl-D). | Use `hasNextLine()` and exit the loop. Covered by the robustness subtask. |
| B | manual (bug) | src/Main.java:31, 50 | Validate input at the command boundary (STYLE) | `type` or `cd` with no argument: `arguments.get(1)` throws `IndexOutOfBoundsException`. | Check `arguments.size() > 1`; print a bash-style message. |
| B | manual (bug) | src/Main.java:50-51, 53 | Validate input at the command boundary (STYLE) | `cd ~` or `cd ~/x` with `HOME` unset: `System.getenv("HOME")` returns null, so `arguments.set(1, null)` and `new File(null)` throws `NullPointerException`. | Treat unset `HOME` as an error message. |
| B | manual (bug) | src/Main.java:74-76 | Process resource handling (PROJECT.md constraint) | `pb.start().waitFor()` is called and nothing is checked for the exit code. Not a leak (inherited IO), so this is advisory-level, but it is listed for the redirection/pipeline subtasks, which will own process streams. | Keep as is for now; revisit in the redirection subtask (Risk: high). |
| B | manual (STYLE) | src/Main.java (whole file) | No `.class` files in the source tree | `src/Main.class` is a stale compiled artifact. It is gitignored, but it still violates the STYLE rule. | Delete it (human or developer decision). Not deleted by the analyzer. |
| B | manual (STYLE) | src/Main.java:1 | Packages: root `shell` | `package src;` does not match the planned `shell` package. Expected to change in the Gradle subtask, so it is a known migration item. | Move to `src/main/java/shell/` in the Gradle subtask. |
| A | manual (STYLE) | src/Main.java:24, 37, 59 | Trailing whitespace: none | Trailing spaces. | Remove. Spotless will fix it in the Gradle subtask. |
| A | manual (STYLE) | src/Main.java:23 | Commented-out code | `//System.err.println(arguments);` (debug leftover). | Remove, or keep as a logged TODO if still needed. |
| A | manual (STYLE) | src/Main.java:9-11 | TODO tracking | Three TODOs. Already tracked in PROJECT.md remaining work. | Keep until the matching subtasks land, then remove. |
| A | manual (STYLE) | src/Main.java:28, 36, 41, 43, 63, 66, 78, 83 | Errors to stderr | Error messages go to stdout (`System.out.println`). STYLE says builtin errors go to stderr. This is a behavior change, so it needs its own acceptance criterion. | Own subtask; do not change in a refactor. |
| A | manual (STYLE) | src/Main.java:13 | Javadoc on public types and members | `public class Main`, `findPath`, `tokenize` have no Javadoc. | Add when the Javadoc gate is set up. |
| A | manual (STYLE) | src/Main.java:115-147 | Braces always used (new code) | Single-statement `if`/`else` without braces in `tokenize`. Existing code, so advisory. | Add braces when `tokenize` is next touched. |
| A | manual (STYLE) | src/Main.java:109 | Naming / one declaration per line (Google base) | `boolean inToken = false, inSingle = false, inDouble = false;` on one line. | Split when touched. |
| A | manual (STYLE) | src/Main.java:66 | Clear error text | `catch IOException` on `getCanonicalPath` prints "failed to execute", which is misleading for a cd failure. | Reword in the cd subtask. |
| A | manual (review) | src/Main.java:31-35 vs 26-50 | Duplication | Builtin names are hard-coded twice: the `type` if-chain and the `switch` cases. STYLE names `BUILTIN_NAMES` as the expected constant. | Single `BUILTIN_NAMES` set, used by `type` and the dispatch. |
| A | manual (review) | src/Main.java:97 | PATH handling | An empty `PATH` entry (`::`) resolves to the current directory, as bash does. Not a bug per se, but worth a note for the security constraint. | Document in the cd/path subtask; no change now. |

### Ponytail review (review only, advisory)
| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| A | ponytail | src/Main.java:31-35, 47-50 | Reuse before writing | Builtin list is duplicated (see above). The JDK `Set.of(...)` plus one lookup covers both places. | Use one constant set. |
| A | ponytail | src/Main.java:109-147 | Simpler state | `inToken`, `inSingle`, `inDouble` could be one state variable (enum or small state). The current version is readable enough; the change is optional. | Optional; only if the tokenizer is rewritten. |
| A | ponytail | src/Main.java:55-67 | Unneeded indirection | `new File` then `file.isAbsolute()` then re-create with `currentDir`. `Path.of(currentDir).resolve(arg)` expresses this in one step and matches the STYLE preference for `java.nio.file`. | Optional; only when cd is changed. |
| A | ponytail | src/Main.java:22-23 | Dead code | The commented debug line is dead code. | Delete. |

Not flagged for removal (per rules): tests (none yet), EOF/empty-input validation, error handling for `IOException` and `InterruptedException`, and interrupt flag restoration.

## Verdict
**PASS** for the baseline (no lint errors; `javac -Xlint:all -Werror` passes). Six blocking-class findings are recorded for the robustness, cd and redirection subtasks. They are pre-existing and advisory at the project level.

## Assumptions
- `javac` is the only lint tool available now. Error Prone, Checkstyle and Spotless are noted as not yet available and were not installed.
- The "Ponytail skill" was not in this session's skill list, so the Ponytail review was done by hand.

## Install request (if any; you stop here until it's approved)
- None. Error Prone, Checkstyle and Spotless are deferred to the Gradle subtask, which will need its own install request.

## Out of scope / follow-ups
- Delete the stray `src/Main.class` (STYLE: no `.class` in source tree).
- Re-run this analyzer after the Gradle subtask to get Error Prone, Checkstyle and Spotless results and replace the manual-review rows with tool rows.

## Hand-off
Next: orchestrator — record the baseline table in `.agents/BASELINE.md` (static-analysis table) and show the summary to the human.
