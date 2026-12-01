# M1-02 document — documentor

**Subtask:** M1-02 `integrationTest` and `e2eTest` suites
**Step:** document
**Result:** DONE. Docs only; no source or test files changed.

## Files changed
- `README.md`: Test section now lists the three suites with their commands and source folders, the all-levels command (`./gradlew test integrationTest e2eTest --rerun-tasks`), and the two system properties (`shell.classpath`, `shell.installDir`). Project layout lists `src/integrationTest/java/` and `src/e2eTest/java/`.
- `CHANGELOG.md`: Unreleased > Added: integrationTest suite, e2eTest suite (runs installDist first), `./gradlew check` runs all three.

## Not changed (by choice)
- Class-level doc comments on `MainProcessIT`, `SuiteWiringIT`, `SuiteWiringE2ETest`: not added. The three classes are package-private test classes, and the M1-01 pass added no Javadoc to tests either. The orchestrator note allowed them "if they match M1-01", so I left the test files untouched.
- `docs/`: does not exist in the repo and M1-02 adds no product feature, so no module page was created.

## Verified (commands actually run)
- `./gradlew integrationTest e2eTest --rerun-tasks`: BUILD SUCCESSFUL; `:installDist` ran before `:e2eTest`.
- `./gradlew check --rerun-tasks`: BUILD SUCCESSFUL; runs test, integrationTest, e2eTest.
- `./gradlew test integrationTest e2eTest --rerun-tasks`: exit 0.
- Result XML counts: unit 1, integration 2 (MainProcessIT, SuiteWiringIT), E2E 1; 0 failures, 0 errors, 0 skipped.

## Discrepancies
- None between docs and behavior.
- The integration suite's `shell.classpath` is set on the test task, and the E2E suite's `shell.installDir` comes from `installDist`. Both match the docs.

## Open notes
- None.

## Simplicity notes
- none

## Install requests
- none
