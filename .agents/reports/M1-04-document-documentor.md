# M1-04 document: documentor

**Subtask:** M1-04 Error Prone + `-Xlint:all -Werror`
**Step:** document
**Result:** DONE. Docs only. No Java code, test, or build file changed by this run.

## Files changed
- `README.md`
  - New "Compiler checks" section (after "Format", before "Project layout"): Error Prone 2.53.0 (plugin `net.ltgt.errorprone` 5.2.0) and javac `-Xlint:all -Werror` run on all four compile tasks; warnings fail the build; command to check the compile tasks; suppression convention (narrowest `@SuppressWarnings("<Check>")`, `// TODO(M3): <reason>`, list of current suppressions).
  - Project layout line for `gradle/libs.versions.toml` now mentions Error Prone.
- `CHANGELOG.md`, Unreleased:
  - Added: Error Prone 2.53.0 / plugin 5.2.0 on every Java compile task; `-Xlint:all -Werror` on every Java compile task.
  - Changed: suppressions added to `Main.main` (`DefaultCharset`), `Main.findPath` (`StringSplitter`), and the stderr drain in `MainProcessIT` (`UnusedVariable`). No behavior change.

## Not changed (by choice)
- No Javadoc added. M1-04 adds no public symbols. The suppressions are annotations with comments; the public signatures are unchanged.
- `docs/` does not exist and was not created. M1-04 adds no product feature (same as the M1-03 precedent).
- `.agents/STYLE.md` is not in the documentor's edit scope, so the suppression convention is recorded in README only. The planner or developer can mirror it into STYLE.md if wanted.

## Verified (commands actually run)
- `./gradlew compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava --rerun-tasks`: BUILD SUCCESSFUL (exit 0), 5 tasks executed. The README command matches this.
- No tests run (documentor scope; the per-change and gate levels are the tester's).
- `git status`: only `README.md` and `CHANGELOG.md` changed by this run.

## Discrepancies
- None between docs and build behavior. The README says Error Prone and `-Xlint:all -Werror` run on every compile task. The green-tester report confirmed `-Xplugin:ErrorProne`, `-Xlint:all` and `-Werror` on all four compile tasks, and the compile above passes.
- The README line 48 (`./gradlew integrationTest` table row) is over 120 columns. It predates this change (present at HEAD); not touched.

## Open notes
- STYLE.md still requires `./gradlew javadoc` with `-Xdoclint:all` to pass, and no javadoc task is configured. This is a project-wide gap noted in M1-03, not an M1-04 issue.
- Checkstyle (M1-05) is not documented here; it belongs to that subtask.
- Untracked `.agents/reports/M1-04-Main.java.pre-lint` is a tester artifact, not part of the docs.

## Simplicity notes
- none

## Install requests
- none
