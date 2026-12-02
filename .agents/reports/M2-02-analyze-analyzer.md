# M2-02 analyze (analyzer)

**Verdict: PASS** (0 blocking findings)

## Scope
- `src/integrationTest/java/shell/support/ShellProcess.java` (new)
- `src/integrationTest/java/shell/ReplIT.java` (new)

## Tools and exact commands
Run with a forced rerun (the tester's run had left these tasks up-to-date, so they were re-executed):

```
./gradlew --console=plain --no-daemon --rerun-tasks spotlessCheck checkstyleIntegrationTest compileIntegrationTestJava
```

No test task was run (`test`, `integrationTest`, `e2eTest`, `check`, `build` were not invoked).

| Task | Tool | Result |
|---|---|---|
| `spotlessCheck` (and `spotlessJavaCheck`) | Spotless + palantir-java-format 2.103.0 | PASS, 0 violations |
| `checkstyleIntegrationTest` | Checkstyle 14.5.0, `config/checkstyle/checkstyle.xml`, `maxWarnings = 0` | PASS. Report `build/reports/checkstyle/integrationTest.xml` lists both files with 0 errors |
| `compileIntegrationTestJava` | javac `-Xlint:all -Werror` + Error Prone 2.53.0 | PASS, no warnings or errors |

Build result: `BUILD SUCCESSFUL`, exit 0.

Coverage note: Error Prone is attached to every `JavaCompile` task by the `net.ltgt.errorprone` plugin, so it covered `compileIntegrationTestJava`. Javadoc (`-Xdoclint:all`) was not run; it is a documentor concern and not part of this subtask's lint.

## Findings

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| advisory | style (STYLE.md, manual) | `src/integrationTest/java/shell/support/ShellProcess.java:12-17` | Javadoc required on public members (`@param`, `@return`, `@throws`) | `DEFAULT_TIMEOUT`, `Result` record and its components, and the `run(...)` overloads have a one-line Javadoc with no `@param`/`@return`/`@throws` tags. `run(...)` throws `AssertionError`/`IllegalStateException`/`UncheckedIOException` without `@throws` | Add the tags. Javadoc is not in the lint task, so this is only a STYLE.md gap. Integration support code, so it is not blocking |
| advisory | style (manual) | `ShellProcess.java:~72-74` | Imports | `java.util.concurrent.ExecutionException` and `java.util.concurrent.TimeoutException` are fully qualified inline in a `catch`, while `TimeUnit` and `CompletableFuture` are imported | Import both exceptions and use simple names |
| advisory | ponytail (review) | `ReplIT.java` (`harness_shellThatDoesNotExit_isKilledAndFailsAtTimeout`) | Simplicity | `Duration.ofNanos(System.nanoTime() - start)` then `isLessThan` is more indirect than needed. `Duration.between(...)` or `assertThat(elapsedMillis)` is simpler. Test code, so it stays; this is wording only | Optional: use `Instant`/`Duration.between` or `System.nanoTime` directly |
| advisory | ponytail (review) | `ShellProcess.java` (`run` `finally`) | Simplicity | `process.descendants().forEach(destroyForcibly)` followed by `if (process.isAlive()) destroyForcibly()` is intentional (the tree is killed even when the parent already exited). The finding is not a removal candidate; it is listed so the reviewer knows the check was considered | None. Keep. Security/resource cleanup, never remove |

No security, resource, or concurrency findings. Checked by hand:
- `try (in)` and `try (OutputStream in ...)` close all streams. Each `Process` is destroyed in `finally`, including on timeout and on `InterruptedException`, which also restores the interrupt flag.
- The swallowed `IOException` on stdin write is commented and justified (the shell may exit before reading stdin). Its output is still checked.
- `drain` runs on the common ForkJoin pool. This is acceptable for two short-lived readers per run. Not a blocking issue.

## Blocking findings
None.

## False positives
None reported by the tools.

## Pre-existing findings
None (both files are new in this subtask; there is no baseline for them).

## Re-check of earlier blocking findings
Not applicable (no earlier analyzer report for M2-02).

## Simplicity notes
- No code to remove in these two files. The harness has one run path and one overload, and no unused abstraction.
