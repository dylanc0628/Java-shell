# M1-05 analyze - analyzer

**Verdict: PASS** (0 blocking findings)

## Tools and commands run
- `./gradlew spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava --console=plain` (cached run: BUILD SUCCESSFUL, all tasks UP-TO-DATE)
- `./gradlew spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava --rerun-tasks --console=plain` (uncached: BUILD SUCCESSFUL, 0 warnings, 0 errors)
- Tools: Spotless + palantir-java-format 2.103.0, Checkstyle 14.5.0 (maxWarnings = 0, severity error), Error Prone 2.53.0 and `-Xlint:all -Werror` (via `compileJava`/`compileTestJava`/`compileIntegrationTestJava`/`compileE2eTestJava`).
- No tests were run (per the lint-only scope).

## Scope
Changed in M1-05: `build.gradle.kts`, `gradle/libs.versions.toml`, `config/checkstyle/checkstyle.xml`, `src/main/java/shell/Main.java` (`@SuppressWarnings` on `tokenize`). All Java sources were checked: `src/main/java/shell/Main.java`, `src/test/java/shell/MainTokenizeSmokeTest.java`, `src/integrationTest/java/shell/{MainProcessIT,SuiteWiringIT}.java`, `src/e2eTest/java/shell/SuiteWiringE2ETest.java`.

## Findings

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| advisory (pre-existing, suppressed) | checkstyle | src/main/java/shell/Main.java:112-115, 121 | NeedBraces, MultipleVariableDeclarations | `tokenize` has unbraced `if` bodies and a multi-variable declaration. Suppressed on the method with a TODO(M3) | Fix in M3 when tokenize moves to Tokenizer (already planned) |
| advisory | ponytail/review | src/main/java/shell/Main.java:110 | n/a | The suppression is a deferral. It is acceptable under the M3 TODO, but it leaves a known style gap in production code | Keep the TODO; no action in M1-05 |

No findings from spotless, Error Prone, `-Xlint:all -Werror`, or Checkstyle on the other files.

## Suppression check
- The suppression is effective. `Main.java` contains real `NeedBraces` violations (line 121 `if (c == '\'') inSingle = false;`, and line 115 multi-variable declaration). With `checkstyle:` suppressions in place, `checkstyleMain` passes. That shows `SuppressWarningsHolder` and `SuppressWarningsFilter` honor the `checkstyle:<CheckName>` form.
- The suppression is scoped to one method, not the file. Good.

## Checkstyle config review (`config/checkstyle/checkstyle.xml`)
- Naming vs STYLE.md table: covered by `TypeName`, `MethodName` (plain camelCase for main, underscore allowed in tests), `LocalVariableName`, `ParameterName`, `LambdaParameterName`, `MemberName`, `ConstantName` (UPPER_SNAKE), `StaticVariableName`, `RecordComponentName`, `PackageName` (lowercase). Covered by `OneTopLevelClass` (one type per file).
- Gaps (advisory, not enforced by any tool): enum constants UPPER_SNAKE (no enum-constant name check in the config; none exist yet), "methods verb first" (not checkable by Checkstyle), `CatchParameterName`/`ClassTypeParameterName` are present. Consider adding an enum constant rule when the first enum lands (M2 `RedirectMode` / `APPEND`).
- Conflicts with palantir: none. The config only checks naming, imports, and braces/declarations. Layout (indent, wrapping, line length, whitespace) is left to palantir, as the file header says. `NeedBraces` and `MultipleVariableDeclarations` do not fight palantir's output (palantir does not add or remove braces or split declarations).
- Test-only exemption: `MainMethodName` suppression for `src/(test|integrationTest|e2eTest)` and `TestMethodName` suppression for `src/main` are correctly scoped by path regex. Verified: test sources pass `checkstyleTest`/`checkstyleIntegrationTest`/`checkstyleE2eTest`.
- Advisory: the config uses `SuppressionSingleFilter` with `files` regex. It uses `[\\/]` which works on Linux and macOS. Fine.

## Dependency / build review (`build.gradle.kts`, `libs.versions.toml`)
- `checkstyle` plugin and `toolVersion` from the catalog: correct (14.5.0 approved 2026-12-01 in PROJECT.md).
- `maxWarnings = 0` with default `ignoreFailures = false`: violations fail the build. The removal of explicit `isIgnoreFailures = false` in the refactor is a no-op change.
- No known vulnerabilities checked (Checkstyle is a dev-only tool, not shipped).

## Simplicity notes (advisory, ponytail review)
- `checkstyle.xml` is minimal. Each rule maps to a STYLE.md rule. Nothing to remove.
- The `TODO(M3)` suppression is a temporary cost. Removing it in M3 is the simplest path; no new abstraction needed.
- The two `SuppressionSingleFilter` entries could be one filter with an alternation, but two entries are clearer. Not worth changing.

## Install requests
None.
