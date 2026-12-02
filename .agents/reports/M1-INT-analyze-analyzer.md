# M1-INT analyze (analyzer)

**Verdict: PASS**

Scope: M1-INT changed no source, build, or test files, so this is a project-wide check of the lint and compile tasks.

## Tools and commands run

```
./gradlew --no-daemon spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava --rerun-tasks
```

No tests were run. `check`, `build`, and `test` were not invoked.

Result: `BUILD SUCCESSFUL in 22s`, exit 0. Tasks executed: spotlessJava, spotlessJavaCheck, spotlessCheck, compileJava, compileTestJava, compileIntegrationTestJava, compileE2eTestJava, checkstyleMain, checkstyleTest, checkstyleIntegrationTest, checkstyleE2eTest.

## Configuration verified (build.gradle.kts)

- `checkstyle { maxWarnings = 0 }`: any Checkstyle warning fails the build. No warnings were printed.
- `errorprone(libs.errorprone.core)`: Error Prone is active during `compileJava`. The build produced no Error Prone diagnostics.
- `options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))`: any javac lint warning would fail the build. None were printed.

## Findings

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| (none) | spotlessCheck | n/a | n/a | No formatting violations | n/a |
| (none) | checkstyle (main, test, integrationTest, e2eTest) | n/a | n/a | No violations (maxWarnings=0) | n/a |
| (none) | Error Prone / javac `-Xlint:all -Werror` | n/a | n/a | No diagnostics in compileJava or the test compile tasks | n/a |

Blocking: 0. Advisory: 0. False positives: none.

## Style and simplicity review

Not run in this subtask. The changed-file scope is empty (no source, build, or test changes), and the tester's report says no files were changed. Nothing to review by hand.

## Install requests

None.

## Simplicity notes

None.
