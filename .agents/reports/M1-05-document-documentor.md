# M1-05 document: documentor

**Subtask:** M1-05 Checkstyle
**Step:** document
**Result:** DONE. Docs only. No Java code, test, or build file changed by this run.

## Files changed
- `README.md`
  - Suppression convention: added the `checkstyle:` prefix form (`@SuppressWarnings("checkstyle:NeedBraces")`).
  - Current suppressions: added Checkstyle `NeedBraces` and `MultipleVariableDeclarations` on `shell.Main.tokenize`.
  - New "Lint (Checkstyle)" section: Checkstyle 14.5.0, config path, what is and is not checked, `maxWarnings = 0`,
    the run command, the rule list, and the path-scoped test-method naming exception.
  - Project layout: `gradle/libs.versions.toml` line mentions Checkstyle; new `config/checkstyle/` line.
- `CHANGELOG.md`, Unreleased:
  - Added: Checkstyle 14.5.0 on all four source sets, rules summary, naming exception.
  - Changed: `Main.tokenize` Checkstyle suppressions with `TODO(M3)`. No behavior change.

## Not changed (by choice)
- No Javadoc added. M1-05 adds no public symbols. The `tokenize` change is an annotation and a comment.
- `docs/` does not exist and was not created. M1-05 adds no product feature (same precedent as M1-03 and M1-04).
- `.agents/STYLE.md` is outside the documentor's edit scope; the Checkstyle suppression form is recorded in README only.

## Verified (commands actually run)
- `./gradlew spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava --rerun-tasks --console=plain`: exit 0. This is the lint command in PROJECT.md and the README's "Lint" section.
- `./gradlew check --dry-run`: the four `checkstyle*` tasks are in the `check` graph, so the README claim "Part of `./gradlew check`" holds.
- No tests run (documentor scope; per-change and gate levels belong to the tester).

## Discrepancies
- None between docs and build behavior. The README's `checkstyle` rule list matches `config/checkstyle/checkstyle.xml`.
- Pre-existing, not touched: `README.md` line for `./gradlew integrationTest` table row is over 120 columns (present at HEAD, noted in M1-04).

## Open notes
- PROJECT.md line 94 lint command still lacks `checkstyleIntegrationTest checkstyleE2eTest` if it was not already updated. The lint command above already includes them. The orchestrator should confirm PROJECT.md (not in documentor scope).
- Enum-constant naming is not checked by Checkstyle yet (analyzer advisory). The README states this explicitly. Revisit when the first enum lands (M2 `RedirectMode`).
- STYLE.md's `./gradlew javadoc` requirement remains a project-wide gap from M1-03; no javadoc task is configured.
- The untracked `.agents/reports/M1-05-Main.java.pre-lint` is a developer or tester artifact and is not part of the docs.

## Simplicity notes
- none

## Install requests
- none
