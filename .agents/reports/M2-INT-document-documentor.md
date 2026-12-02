# M2-INT document (documentor)

**Subtask:** M2-INT M2 integration: harness isolation
**Step:** document
**Level:** integration, **Kind:** backfill
**Result:** DONE. Class Javadoc expanded in `HarnessIT.java`; CHANGELOG entry added under Unreleased, Added. No test logic changed.

## Files changed
- `src/integrationTest/java/shell/HarnessIT.java`: class Javadoc only. It now lists the two pinned behaviors (environment seen by the child, separate and complete capture of 1 MiB per stream), notes that the working directory is compared by real path and that an absent `HOME` is empty, and states that the tests use a `script` helper on a temporary `PATH` and never read the developer's real `HOME` or `PATH`.
- `CHANGELOG.md`, Unreleased, Added: entry for `HarnessIT` (3 tests), placed before the `ReplIT` entry, same pattern as the M2-02 to M2-06 entries.

## Not changed (by choice)
- Test methods have no Javadoc. Names carry the behavior, as in the other IT classes.
- Known issues: none new. The characterize report lists no suspected bugs for this subtask.
- `README.md`: no new command, layout change, or run instruction.
- `docs/`: does not exist. M2-INT adds no product feature. Architecture and usage pages belong to the wrap-up pass.

## Verified
- Java diff is limited to the class Javadoc block (comment only).
- Executed `./gradlew --no-daemon --console=plain spotlessCheck checkstyleIntegrationTest`: BUILD SUCCESSFUL.
- `javadoc` does not cover the `integrationTest` source set, so it was not run for this file (same as M2-06).
- Tests were not run (documentor scope).

## Discrepancies
- None.

## Open notes
- `.agents/SUBTASKS.md` status update (`document` to `done`) is the orchestrator's job. `SUBTASKS.md` already shows a modification in the working tree that this step did not make.

## Simplicity notes
- none

## Install requests
- none
