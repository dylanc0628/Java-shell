# M1-E1 analyze re-check (analyzer)

**Subtask:** M1-E1 E2E smoke through the start script (E1)
**Step:** analyze (re-check after fix-tester-1)
**Scope:** `src/e2eTest/java/shell/support/InstalledShell.java`, `src/e2eTest/java/shell/SmokeE2ETest.java`
**Verdict:** PASS (0 blocking findings)

## Tools and commands

1. `./gradlew --rerun-tasks spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava compileE2eTestJava`
   - Result: BUILD SUCCESSFUL in 3s, 11 actionable tasks, all executed (no cache). No warnings or errors in the output.
   - `compileJava` and `compileE2eTestJava` use the `-Xlint:all -Werror` and Error Prone configuration from the build, as in the first analyze run.
   - Tests were not run. The tester owns test execution.
   - No `ponytail` review skill is in the available skill list, so the simplicity review was done by hand.

## Prior advisories

| # | Status | Notes |
|---|---|---|
| 1 | Resolved | stdin is now written by a daemon thread (`feed`), so a full pipe cannot block the caller past the timeout. The writer closes the stream via try-with-resources. |
| 2 | Resolved | The post-`destroyForcibly()` wait is now bounded by `KILL_TIMEOUT` (10 s). If the process still does not exit, the test fails with an `AssertionError`. |
| 3 to 8 | Unchanged, still advisory | `drain` on the common ForkJoin pool; fully qualified `java.io.UncheckedIOException`; test name `…_shellThatNeverExits_…` wording; orphaned `sleep` grandchild; repeated setup in the timeout tests; naive `env` parsing. |

## Review of the fix

- **Stdin writer thread.** It is a daemon, so it cannot keep the JVM alive. Once the shell exits, the pipe breaks and the write throws `IOException`, which ends the thread. After `destroyForcibly()`, the pipe closes too, so the writer also ends. No leak was found.
- **Swallowed `IOException` in the writer.** This is intentional, since the shell may exit before reading all input. It does not hide real failures: the test still asserts on stdout, stderr, and the exit code, and a shell that never reads its input is caught by the timeout. Advisory only: a short comment already says this, so no change is needed.
- **Bounded kill wait.** The `AssertionError` on the kill-timeout path is a real failure, not a swallowed one. The drain futures may stay pending until the process dies, but they are daemon-pool tasks, so this is acceptable.
- **Success path.** `out.join()` and `err.join()` rethrow a drain failure as `CompletionException` (wrapping `UncheckedIOException`), so read errors surface rather than being hidden.
- **New test** (`launcher_largeStdinToShellThatNeverReads_failsWithinBoundedTime`). It uses a 4 MB payload to a shell that never reads, and it asserts the timeout message and an elapsed time under 15 s. It has `@Timeout(60)`. Checkstyle and Spotless pass for it.

## Findings

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| advisory (pre-existing) | manual | InstalledShell.java (`drain`) | robustness | `drain` uses the common ForkJoin pool. Two blocking reads per run can starve it on small CI machines. | Use a dedicated daemon thread per stream or an injected executor. |
| advisory (pre-existing) | manual | InstalledShell.java (`drain`) | style | `java.io.UncheckedIOException` is fully qualified inline. | Add an import. |
| advisory (pre-existing) | manual | SmokeE2ETest.java (`launcher_shellThatNeverExits_…`) | naming | The name says "never exits", but the helper runs `sleep 5` with a 2 s timeout. | Rename to `…_shellExceedsTimeout_…`. |
| advisory (pre-existing) | manual | SmokeE2ETest.java (`launcher_shellThatNeverExits_…`) | robustness | The `sleep` grandchild is not killed on destroy and can hold the pipes open for up to 5 s. | Acceptable for a smoke test. Optionally kill descendants via `ProcessHandle.descendants()`. |
| advisory (pre-existing) | manual | SmokeE2ETest.java (timeout tests) | DRY | bin/home/work setup is repeated across the two timeout tests. | Extract a helper. |
| advisory (pre-existing) | manual | SmokeE2ETest.java (`launcher_childEnvironment_…`) | robustness | `env` output parsing misreads multi-line values. Latent with the current small env. | Add a comment stating the assumption. |
| advisory | manual | InstalledShell.java (`feed`) | robustness | The writer swallows `IOException` by design. A comment exists, but it does not say that the stdout and exit-code assertions are what catch real failures. | Optional one-line clarification in the comment. |

## Blocking findings

None.

## Simplicity notes (advisory, tool `ponytail`, review only)

- `InstalledShell` still has four `run` overloads. Each is used by at least one test, so none is clearly removable.
- The `feed` helper is the smallest way to get the off-thread write. No simpler construct was found.
- No test, validation, or error-handling code is flagged for removal.

## Notes

- Blocking findings from the first analyze run (none) are still clear. Advisories #1 and #2 are resolved.
- No new thread leaks, no swallowed failures that hide assertions, and no new lint or compile findings.
