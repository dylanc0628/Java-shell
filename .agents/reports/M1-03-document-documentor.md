# M1-03 document: documentor

**Subtask:** M1-03 Spotless + palantir-java-format
**Step:** document
**Result:** DONE. Docs only. No Java code, test, or build file changed by this run.

## Files changed
- `README.md`: new "Format" section (`./gradlew spotlessCheck`, part of `check`; `./gradlew spotlessApply`; covers all four source sets; palantir-java-format 2.103.0, 4-space indent, 120 columns). Project layout line for `gradle/libs.versions.toml` now mentions Spotless and palantir-java-format.
- `CHANGELOG.md`, Unreleased:
  - Added: Spotless 8.12.0 with palantir-java-format 2.103.0 via the version catalog.
  - Changed: one-time `spotlessApply` reformat of `Main.java` and `MainProcessIT.java` (layout only).

## Not changed (by choice)
- No Javadoc added. M1-03 adds no public symbols; `Main.java` changed only in layout.
- `docs/` does not exist. No module page was created because M1-03 adds no product feature.
- `README.md` Contributing section already points to `.agents/STYLE.md` and PROJECT.md, so it was not changed.

## Verified (commands actually run)
- `./gradlew spotlessCheck --rerun-tasks`: BUILD SUCCESSFUL (exit 0).
- `./gradlew check --dry-run`: `:spotlessCheck` is in the graph, alongside `:test`, `:integrationTest`, `:e2eTest`.
- `./gradlew spotlessApply --dry-run`: exit 0. The real apply was not run again, since the tree is already formatted.
- `git status`: the only source-tree changes are the four files already listed by the developer (`Main.java`, `MainProcessIT.java`, `build.gradle.kts`, `libs.versions.toml`).

## Discrepancies
- None between docs and behavior.

## Open notes
- STYLE.md requires `./gradlew javadoc` with `-Xdoclint:all` to pass, but there is no javadoc task configured yet. This is not an M1-03 issue; it is an open gap for the project as a whole and was not added here.
- Untracked `.agents/reports/M1-03-Main.java.pre-format` is a tester artifact (not part of the docs).

## Simplicity notes
- none

## Install requests
- none
