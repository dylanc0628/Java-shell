# M1-INT document (documentor)

**Verdict: done.** README.md updated. CHANGELOG.md and `docs/` unchanged (see below). No source, build, or test files touched.

## Files changed

- `README.md`, Test section:
  - `check` row now lists the lint tasks too (`spotlessCheck` and the four Checkstyle tasks). The old row said it ran only the three suites, which is incomplete.
  - Added a note: use `--rerun-tasks` or the `clean*` tasks to force every suite to re-run. `--rerun` applies only to the last task named.
  - Added a paragraph: suites are isolated (each report lists only its own classes), `e2eTest` depends on `installDist`, and the lint and compile tasks run no tests.
- `README.md`, Lint (Checkstyle) table: the `checkstyle*` row now states it does not run tests.

## Verified against the build

- `./gradlew --offline check --dry-run` includes `:test`, `:integrationTest`, `:e2eTest`, `:installDist` (via `:e2eTest`), `:spotlessCheck` and the four `checkstyle*` tasks.
- `./gradlew --offline spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava --dry-run` lists no `:test`, `:integrationTest` or `:e2eTest` task. It lists only compile and `testClasses` tasks.
- `./gradlew --offline cleanTest cleanIntegrationTest cleanE2eTest --dry-run` succeeds. This is the command the README now recommends.
- `build.gradle.kts` matches: `check.dependsOn(integrationTest, e2eTest)`; `e2eTest` testTask `dependsOn(tasks.installDist)`.
- The `--rerun` behavior comes from the tester's report (`M1-INT-red-tester-1.md`): `test` and `integrationTest` showed UP-TO-DATE under `--rerun`. I did not re-run it here.

## Not changed, and why

- **CHANGELOG.md:** no entry added. M1-INT adds no feature and changes no behavior. The existing Unreleased entries already describe the Gradle wiring (`check` runs the three suites, `e2eTest` runs `installDist`). Tell me if you want an entry anyway.
- **docs/:** the directory does not exist. Nothing in the subtask adds a module page, and the architecture and usage pages belong to the wrap-up step.
- **Doc comments:** no public symbols were added or changed in this subtask.

## Discrepancies

None between the docs and the build. The README's existing `shell.classpath` and `shell.installDir` descriptions match `build.gradle.kts`.

## Simplicity notes

None.

## Install requests

None.
