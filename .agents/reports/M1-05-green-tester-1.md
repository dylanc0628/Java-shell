# M1-05 green tester report (Attempt 1/3)

Result: ALL PASS. AC1-AC4 met.

- AC1 PASS: `./gradlew checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest --rerun-tasks` BUILD SUCCESSFUL, 0 violations. build.gradle.kts has maxWarnings = 0, isIgnoreFailures = false.
- AC2 PASS: checkstyle.xml has OneTopLevelClass, AvoidStarImport, NeedBraces, MultipleVariableDeclarations and the naming checks (package, type, method, local, parameter, lambda, catch, record component, member, type parameters, constant, static). It has no indentation, line-length or whitespace modules. `spotlessApply` changed nothing (git status unchanged), and Checkstyle still passes afterwards.
- AC3 PASS: the diff of Main.java against M1-05-Main.java.pre-lint is only a `// TODO(M3): ...` comment and `@SuppressWarnings({"checkstyle:NeedBraces","checkstyle:MultipleVariableDeclarations"})` on `tokenize`. That is narrow and limited to that method.
- AC4 PASS: a temporary src/test/java/shell/TmpWildcard.java with `import java.util.*;` made checkstyleTest fail with `[AvoidStarImport] ... java.util.*` (BUILD FAILED, 1 error). After deleting the file, checkstyleTest passed. No temp files remain.

## Suites
- `./gradlew test integrationTest --rerun-tasks`: BUILD SUCCESSFUL. unit 1/1 pass, integration 2/2 pass.
- spotlessCheck: pass.
- Smoke transcript: matches the characterize report. That covers the main script with exit 0, the empty line giving IndexOutOfBoundsException, and EOF after `echo hi` giving `hi` then NoSuchElementException. These are the known suspected bugs, unchanged.

## Notes
- The unit test and integration tests are existing characterization tests. No new tests were needed in this step.
- All acceptance criteria for M1-05 are met.
- The PROJECT.md lint command already lists checkstyleIntegrationTest and checkstyleE2eTest.
