# M1-04 analyze - analyzer

**Verdict: PASS** (0 blocking, 0 advisory from tooling; 2 advisory notes below)

## Tools and commands
- `./gradlew --offline --rerun-tasks spotlessCheck compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava`
  - Result: BUILD SUCCESSFUL, exit 0, 7 tasks executed (no cache hits). No javac or Error Prone warnings were emitted; `-Werror` is active.
- Error Prone and `-Xlint:all -Werror` run inside the compile tasks. The tester's green and refactor reports confirm `-Xplugin:ErrorProne`, `-Xlint:all`, and `-Werror` in all four compile tasks. I did not re-verify the flags myself.
- Checkstyle: not run (M1-05).
- No tests were run (analyzer scope).

## Findings
No findings from spotlessCheck or the compile tasks.

## Suppression review (Main.java and MainProcessIT.java)
| Location | Suppression | Scope | Assessment |
|---|---|---|---|
| src/main/java/shell/Main.java `main` | `@SuppressWarnings("DefaultCharset")` + `TODO(M3)` | method | Narrowest practical scope. Justified: `Scanner(System.in)` uses the platform charset, and behavior is pinned. Tracked for M3. |
| src/main/java/shell/Main.java `findPath` | `@SuppressWarnings("StringSplitter")` + `TODO(M3)` | method | Narrowest practical scope. Justified: `String.split(File.pathSeparator)` is a single-char literal-safe split and behavior is pinned. Tracked for M3. |
| src/integrationTest/java/shell/MainProcessIT.java `err` | `@SuppressWarnings("UnusedVariable")` + comment | local variable | Narrowest scope. Justified by the comment: stderr must be drained to avoid blocking the child on a full pipe. Test code only. |

All three suppressions are on the smallest enclosing element, each has a stated reason, and none covers a whole class.

## Advisory notes
1. **advisory | error-prone | src/integrationTest/java/shell/MainProcessIT.java:28 | UnusedVariable | `err` is assigned but never read.** Suggested fix: keep the suppression as is. The drain is required, so the variable is not really unused. Alternative: call `drain(...)` without assigning, and then Error Prone may still flag the unused return value, so the suppression is probably the cleanest option.
2. **advisory | ponytail | src/main/java/shell/Main.java:95 | simplicity | `findPath` uses `String.split(File.pathSeparator)`.** Standard library already covers this, so no change is needed. Not a simplicity issue. Listed only to confirm it was checked. No other simplicity findings in the M1-04 diff: the `errorprone` dependency and the `withType<JavaCompile>` block are the minimal wiring for the criteria.

## Baseline comparison
`.agents/BASELINE.md` lists no pre-existing lint findings. Error Prone and `-Xlint:all -Werror` are new in this subtask, and no new findings were introduced.

## Dependency approval
Error Prone plugin 5.2.0 and error_prone_core 2.53.0 are listed in `.agents/PROJECT.md` under Approved dependencies & tools (2026-11-30, M1-04). No install request is needed.

## Re-check status
Not a re-check. First analyze pass for M1-04.
