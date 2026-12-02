# M2-02 document: documentor

**Subtask:** M2-02 Subprocess harness + characterize REPL loop
**Step:** document
**Result:** DONE. Doc comments and one CHANGELOG entry added. No code, test logic, or build file changed.

## Files changed
- `src/integrationTest/java/shell/support/ShellProcess.java`: analyzer advisory 1 closed.
  - Class-level Javadoc now states that calls are independent (no shared state, safe to run concurrently) and where the classpath comes from (`shell.classpath`).
  - `DEFAULT_TIMEOUT`: documented (20 seconds).
  - `Result` record: `@param` for all three components.
  - `run(cwd, env, stdin)`: `@param`, `@return`, `@throws` (AssertionError, IllegalStateException, UncheckedIOException).
  - `run(cwd, env, stdin, timeout)`: `@param`, `@return`, `@throws`, plus a complexity note. The `@throws AssertionError` covers timeout (tree killed), output not readable within 5 s, and interrupt (flag restored). These match the code.
- `src/integrationTest/java/shell/ReplIT.java`: class-level Javadoc added. It says the tests pin current behavior, and that `suspected-bug` tests pin crashes M4 will fix (class name and exit code 1, no line numbers).
- `CHANGELOG.md`, Unreleased, Added: two entries, one for `ShellProcess` and one for `ReplIT` (11 tests, 4 `suspected-bug`).

## Not changed (by choice)
- `README.md`: the integration test row and project layout already cover this. No new command.
- `docs/`: does not exist. M2-02 adds no product feature. Architecture and usage pages belong to wrap-up.
- Private constructor of `ShellProcess` and test methods in `ReplIT` have no Javadoc. STYLE.md requires it on public members only, and `ReplIT` is package-private.

## Verified (commands actually run)
- `./gradlew --console=plain spotlessCheck checkstyleIntegrationTest`: BUILD SUCCESSFUL, exit 0. No formatting change was needed, so `spotlessApply` was not run.
- Doclint: `javadoc -Xdoclint:all` on the two edited files, with JUnit/AssertJ jars from the Gradle cache on the classpath. Exit 0, no diagnostics. This is an ad hoc check: no `javadoc` Gradle task is configured for the integration source set, and the output was not kept.
- Not run: tests (documentor scope; the tester owns test runs).

## Discrepancies
- None. The `run` `@throws` and complexity text match the code and the tester's report (11 ReplIT tests, 4 `suspected-bug` tests).

## Open notes
- The analyzer's other advisories (fully qualified `ExecutionException`/`TimeoutException` in a catch, and the `Duration.ofNanos` assertion wording) are code and test style, not doc. They are left for the developer or a later refactor. Not changed here.
- `.agents/SUBTASKS.md` status update is the orchestrator's job.

## Simplicity notes
- none

## Install requests
- none
