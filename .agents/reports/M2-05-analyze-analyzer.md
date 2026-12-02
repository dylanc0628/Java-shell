# M2-05 analyze (analyzer)

**Verdict: PASS** (0 blocking findings)

## Scope
- Changed file: `src/integrationTest/java/shell/PathLookupIT.java` (new, 191 lines, 13 tests).
- No `src/main` changes in this subtask.

## Tools and commands run
1. `./gradlew --no-daemon spotlessCheck checkstyleIntegrationTest compileIntegrationTestJava`: BUILD SUCCESSFUL (up-to-date cache).
2. `./gradlew --no-daemon --rerun-tasks spotlessCheck checkstyleIntegrationTest compileIntegrationTestJava`: BUILD SUCCESSFUL, all tasks executed uncached (includes `spotlessJavaCheck` palantir-java-format, `compileJava` with Error Prone and `-Xlint:all -Werror`, `compileIntegrationTestJava`, `checkstyleIntegrationTest`).
3. Checkstyle XML check: `build/reports/checkstyle/integrationTest.xml` contains 0 `<error` entries.

No tests were run (per the rules for analyzers and the build-tool constraint).

## Findings

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| (none) | spotless | n/a | palantir-java-format | no formatting violations | n/a |
| (none) | checkstyle | n/a | integrationTest rules | 0 violations | n/a |
| (none) | javac / Error Prone | n/a | `-Xlint:all -Werror` | not applied to test source sets (configured on `compileJava` only, per PROJECT.md); `compileIntegrationTestJava` succeeded | optional: extend the compiler args to test source sets later |

### Advisory (manual review, STYLE.md and simplicity)
- `PathLookupIT.java:173` and `:187`: `lookup_absolutePathName_*` tests depend on the host having `/bin` and `/usr/bin` layout. The `/bin/sh` join case is robust (the joined path does not exist), but the test name reads as if it depends on the real `/bin/sh`. Advisory only; the tests are tagged `suspected-bug` and document current behavior.
- `PathLookupIT.java:23`: class-level Javadoc present; individual test methods have no Javadoc. Acceptable for test methods under the project's Javadoc rule (public members only), so no action.
- Ponytail (review only): the `script` and `path` helpers are small and used across many tests, so they stay. No removable abstraction found. Nothing flagged.

### False positives
None.

## Pre-existing vs new
Lint and static analysis report zero findings on the changed file, so there are no baseline or new findings to compare against. The baseline items in `.agents/BASELINE.md` (src/Main.java bug patterns) are out of this subtask's scope and unchanged.

## Re-check of earlier blocking findings
None recorded for M2-05 (tester report lists no analyzer findings). Nothing to re-check.

## Install requests
None.

## Simplicity notes
None.
