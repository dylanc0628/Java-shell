# M2-06 document (documentor)

**Subtask:** M2-06 Characterize external execution
**Step:** document
**Result:** DONE. Class Javadoc expanded in `ExternalCommandIT.java`; CHANGELOG entry added under Unreleased, Added. No test logic changed.

## Files changed
- `src/integrationTest/java/shell/ExternalCommandIT.java`: class Javadoc only. It now lists the pinned behaviors (AC1 to AC7) and the not-pinned case (child stdin, shared with the `Scanner` read-ahead buffer).
- `CHANGELOG.md`, Unreleased, Added: entry for `ExternalCommandIT` (7 tests), same pattern as the M2-02 to M2-05 entries.

## Not changed (by choice)
- Test methods have no Javadoc. Names carry the behavior, as in the other IT classes.
- Known issues: not changed. The human-approved result has no suspected bugs, so there is nothing to add.
- `README.md`: no new command, layout change, or run instruction.
- `docs/`: does not exist. M2-06 adds no product feature. Architecture and usage pages belong to the wrap-up pass.
- Error Prone: the CHANGELOG already says it runs on every Java compile task (including integration tests). No new entry needed.

## Verified
- Java diff is limited to the class Javadoc block.
- Executed `./gradlew --no-daemon spotlessCheck checkstyleIntegrationTest javadoc`: BUILD SUCCESSFUL (exit 0). Checkstyle XML reports 0 `<error>` entries. `javadoc` was UP-TO-DATE and does not cover the `integrationTest` source set.
- Tests were not run (documentor scope).

## Discrepancies
- None in the files I touched.

## Open notes
- `.agents/SUBTASKS.md` status update (`document` to `done`) is the orchestrator's job.

## Simplicity notes
- none

## Install requests
- none
