# M2-04 document: documentor

**Subtask:** M2-04 Characterize `cd`
**Step:** document
**Result:** DONE. One CHANGELOG entry added, one Known issues bullet added. No Java source, test, or build file changed.

## Files changed
- `CHANGELOG.md`, Unreleased, Added: entry for `CdIT` (15 tests, three `suspected-bug`), same pattern as the M2-02 `ReplIT` and M2-03 `BuiltinsIT` entries.
- `CHANGELOG.md`, Unreleased, Known issues: new bullet for `cd ~` with `HOME` unset (`NullPointerException`, exit 1) and `cd ~/x` with `HOME` unset (path `null/x`). The existing bullet already covers `cd` with no argument, so it was not changed. The bullet points to M4-05, which the SUBTASKS.md plan names as the fix.

## Not changed (by choice)
- `src/integrationTest/java/shell/CdIT.java`: the class Javadoc already covers the `suspected-bug` tag, the M4 fix schedule, and the assertions on exception class names and exit codes. It matches the `ReplIT` and `BuiltinsIT` wording. Test methods have no Javadoc, as in the earlier backfill suites (package-private class; names carry the behavior).
- `README.md`: no new command, layout change, or run instruction.
- `docs/`: does not exist. M2-04 adds no product feature. Architecture and usage pages belong to the wrap-up pass.

## Verified
- Checked the CHANGELOG wording against `CdIT.java` (test count 15, the three tags, and the exception names and exit codes in the assertions) and against the M2-04 tester report (AC grouping and the suspected-bug list).
- Checked the M4 references against `.agents/SUBTASKS.md` (M4-05 is `cd` with no argument / `HOME` unset).
- Not run: no build or test command. The edits are CHANGELOG text only, so no Javadoc, Spotless, or Checkstyle input changed.

## Discrepancies
- None.

## Open notes
- The `cd` with no argument crash was already listed under Known issues before this subtask. This subtask adds the new `HOME`-unset crashes only.
- `.agents/SUBTASKS.md` status update is the orchestrator's job.

## Simplicity notes
- none

## Install requests
- none
