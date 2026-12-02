# M1-E1 analyze (analyzer)

**Subtask:** M1-E1 E2E smoke through the start script (E1)
**Step:** analyze
**Scope:** `src/e2eTest/java/shell/support/InstalledShell.java`, `src/e2eTest/java/shell/SmokeE2ETest.java`
**Verdict:** PASS (0 blocking findings)

## Tools and commands

1. `./gradlew --no-daemon spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava compileE2eTestJava`
   - First run: BUILD SUCCESSFUL, but all tasks were UP-TO-DATE (cached).
2. `./gradlew --no-daemon --rerun-tasks spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava compileE2eTestJava`
   - Uncached rerun: BUILD SUCCESSFUL in 8s. No warnings or errors in the output.

Tool coverage:
- Spotless (palantir-java-format, `spotlessCheck`): pass.
- Checkstyle 14.5.0 (`maxWarnings = 0`): pass for main, test, integrationTest and e2eTest.
- `compileJava` / `compileE2eTestJava`: pass with `-Xlint:all -Werror` and Error Prone (the errorprone plugin applies to every JavaCompile task).
- Tests were not run. The tester owns test execution.
- No `ponytail` review skill is in the available skill list, so the simplicity review was done by hand.

## Findings

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| advisory | manual | InstalledShell.java (`run`, stdin write) | robustness | `stdin.getBytes` is written on the calling thread with no timeout. A payload larger than the pipe buffer (about 64 KB) while the shell isn't reading would block past the intended timeout. Current inputs are tiny, so this is latent. | Write stdin from an async task, or document the small-input limit in the Javadoc. |
| advisory | manual | InstalledShell.java (timeout branch) | robustness | After `destroyForcibly()`, `process.waitFor()` has no bound. | Use `waitFor(…)` with a short bound, then fail. |
| advisory | manual | InstalledShell.java (`drain`) | robustness | `drain` uses `CompletableFuture.supplyAsync`, which runs on the common ForkJoin pool. Two blocking reads per run can starve it on small CI machines. | Use a dedicated daemon thread per stream, or an injected executor. |
| advisory | manual | InstalledShell.java (`drain`) | style | `java.io.UncheckedIOException` is fully qualified inline. | Add an import. |
| advisory | manual | SmokeE2ETest.java (`launcher_shellThatNeverExits_…`) | naming | The test name says the shell "never exits", but the helper runs `sleep 5` and the timeout is 2 s. It really tests "takes longer than the timeout". | Rename to `…_shellExceedsTimeout_…`, or leave as is and note the wording. |
| advisory | manual | SmokeE2ETest.java (`launcher_shellThatNeverExits_…`) | robustness | The `sleep` grandchild is not killed when the launcher is destroyed, so it can outlive the test for up to 5 s and hold the pipes open. The start script uses `exec`, so the JVM itself is killed. | Acceptable for a smoke test. Optionally kill the process tree (`ProcessHandle.descendants()`). |
| advisory | manual | SmokeE2ETest.java (`launcher_shellThatNeverExits_…`) | DRY | The test repeats the bin/home/work setup from `InstalledShell.run(stdin, tempDir)`. | Extract a small helper, or call the overload that takes a timeout. |
| advisory | manual | SmokeE2ETest.java (`launcher_childEnvironment_…`) | robustness | Parsing `env` output by splitting lines on `=` misreads multi-line values. Today the env is small, so this is latent. | Acceptable as is. A comment noting the assumption would help. |

## Checks against STYLE.md and shared launcher conventions

- Env cleared (`env.clear()`), then only `JAVA_HOME`, `PATH` and `HOME` are set: pass.
- Stdout and stderr drained concurrently: pass.
- Stdin written and closed (try-with-resources): pass.
- Timeout with `destroyForcibly`, then an `AssertionError` that names the stdin and the stdout so far: pass.
- `@Timeout` on every process test (3 of 3): pass.
- Helper scripts are `#!/bin/sh` files written into a `@TempDir` bin dir and made executable: pass.
- Naming: `SmokeE2ETest` matches `<Scenario>E2ETest`. Test names follow `method_condition_result`: pass.
- Javadoc on the public class and public methods: pass.
- No unused imports and no wildcard imports: pass.
- Line length is under 120: pass (Spotless and Checkstyle).

## Simplicity notes (advisory, tool `ponytail`, review only)

- `InstalledShell` has four overloads of `run`. The 4-argument form with the default timeout is needed by the test that uses the explicit timeout, so all four are reasonable. The record `Result` is the minimal return type.
- The `run(stdin, tempDir)` convenience overload is justified because two tests use it. Nothing is clearly removable.
- No test, validation, or error-handling code is flagged for removal.

## Blocking findings

None.

## Notes

- All `checkstyle*`, `spotlessCheck`, and `compile*` tasks passed uncached.
- The findings above are all advisory. None is a new bug, a sanitizer hit, or a lint error.
