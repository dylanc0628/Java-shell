# M2-E3 document (documentor)

**Subtask:** M2-E3 E2E external command with args and cwd (E3)
**Step:** document
**Level:** e2e, **Kind:** backfill
**Result:** DONE. CHANGELOG entry added under Unreleased, Added. No Java file changed; no test logic changed.

## Files changed
- `CHANGELOG.md`: Unreleased, Added. New entry for `ExternalCommandE2ETest` (1 test), same pattern as the M2-E2 `NavigationE2ETest` entry.

## Not changed (by choice)
- `src/e2eTest/java/shell/ExternalCommandE2ETest.java`: class Javadoc already present (added by the tester). It matches the test: quoted args stay one arg, the child runs in the real `sub` dir, `type` prints `hello is <absolute path>`, child output goes to stdout unchecked for exact stream, `$PWD` not asserted. No edit needed.
- Test method has no Javadoc. The name carries the behavior, as in M2-E2 and the other test classes.
- `README.md`: no new command, layout change, or run instruction.
- `docs/`: does not exist. M2-E3 adds no product feature. Architecture and usage pages belong to the wrap-up pass.

## Verified
- `./gradlew --no-daemon javadoc checkstyleE2eTest spotlessCheck`: BUILD SUCCESSFUL (exit 0). Tasks were up-to-date, so no fresh compile was forced.
- Note: the `javadoc` task covers only the main source set, so it does not check the E2E Javadoc. Checkstyle and Spotless pass on the file.
- Tests were not run (documentor scope).

## Discrepancies
- None.

## Open notes
- `.agents/SUBTASKS.md` status update (`document` to `done`) is the orchestrator's job.

## Simplicity notes
- none

## Install requests
- none
