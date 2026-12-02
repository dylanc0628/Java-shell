# M2-03 document: documentor

**Subtask:** M2-03 Characterize `echo`, `type`, `pwd`
**Step:** document
**Result:** DONE. Class Javadoc and one CHANGELOG entry added. No test logic, source, or build file changed.

## Files changed
- `src/integrationTest/java/shell/BuiltinsIT.java`: class-level Javadoc now notes the `suspected-bug` tag (the `type` with no argument crash, `IndexOutOfBoundsException`, exit code 1), that M4 is scheduled to fix it, and that the assertions check the exception class name and exit code, not line numbers. Same wording pattern as `ReplIT`.
- `CHANGELOG.md`, Unreleased, Added: one entry for `BuiltinsIT` (11 tests, one `suspected-bug`). The existing "Known issues" entry already lists the `type` with no argument crash, so it was not changed.

## Not changed (by choice)
- `README.md`: no new command or layout change. The integration suite is already listed.
- `docs/`: does not exist. M2-03 adds no product feature. Architecture and usage pages belong to wrap-up.
- Test methods in `BuiltinsIT` have no Javadoc. The class is package-private, and STYLE.md requires Javadoc on public members only. The test names carry the behavior.

## Verified (commands actually run)
- `./gradlew --console=plain spotlessCheck checkstyleIntegrationTest`: BUILD SUCCESSFUL, exit 0, after the Javadoc edit. No formatting change needed.
- Not run: `javadoc -Xdoclint:all` on the file. The new text uses only `{@code}` and plain prose, so no doclint issue is expected, but this was not executed.
- Not run: tests (documentor scope; the tester owns test runs). The edit is comment-only, so test results from the tester's run still apply.

## Discrepancies
- None. The Javadoc and CHANGELOG text match the tester's report (11 tests, `AC6` pinned as `suspected-bug`) and the test code.

## Open notes
- `.agents/SUBTASKS.md` status update is the orchestrator's job.
- `docs/` and the wrap-up README/architecture/usage pages are still pending for the final pass.

## Simplicity notes
- none

## Install requests
- none
