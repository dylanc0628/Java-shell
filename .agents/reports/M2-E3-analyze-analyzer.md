# M2-E3 analyze (analyzer)

Subtask: M2-E3 E2E external command with args and cwd (E3). Kind: backfill. Level: e2e.
Scope: `src/e2eTest/java/shell/ExternalCommandE2ETest.java` (the only file in scope).

## Tools and commands
| Tool | Command | Result |
|---|---|---|
| Spotless (palantir-java-format) | `./gradlew spotlessCheck` | pass |
| Checkstyle (E2E suite, `maxWarnings = 0`) | `./gradlew checkstyleE2eTest` | pass, 0 warnings |
| javac + Error Prone + `-Xlint:all -Werror` | `./gradlew compileE2eTestJava --rerun` | pass (forced re-run, so no cached result was reused) |
| Manual check (STYLE.md) | `awk` line length, `grep -P` tabs and trailing whitespace, `tail -c1` final newline, `grep` wildcard imports | pass: no line over 120, no tabs, no trailing whitespace, final newline present, no wildcard imports |

No tests were run (analysis only). Spotless ran in check mode and modified no files.

## Findings
None.

## Manual STYLE.md review
- Naming: class `ExternalCommandE2ETest` matches `<Scenario>E2ETest.java`. Test method `externalCommand_afterCdWithQuotedArgs_getsSeparateArgsRealCwdAndTypeShowsAbsolutePath` follows `method_condition_result`. Checkstyle's test-method rule allows the underscores.
- Layout: JUnit 5 + AssertJ, `@TempDir`, temp `bin` and `home` dirs (no reliance on the developer's real `HOME`/`PATH`), Arrange/Act/Assert, one behavior. Compliant.
- Javadoc: not required, since the class is package-private and not public API. The class Javadoc is present anyway.

## Simplicity notes (Ponytail review, manual; the Ponytail skill is not in the available skill list)
- Advisory, tool `ponytail`: the `hello` helper prints an `env=[$PWD]` line that the test never asserts. The Javadoc says this is deliberate (it documents that `$PWD` is not updated on `cd`), so it is pinned behavior and not dead code. Keep it unless the human prefers a smaller helper. No other removable code.

## Pre-existing findings (baseline)
Not applicable. The file is new in this subtask, and the baseline items are outside its scope.

## Verdict: PASS
0 blocking, 0 advisory lint or format findings, 1 advisory simplicity note (ponytail). No new or worsened findings.
