# M1-02 · refactor · developer · attempt 1

**Result:** DONE

## Did
- Reviewed build.gradle.kts against the Ponytail ladder. No change needed.

## Files changed
- none

## Commands run
```
./gradlew assemble testClasses integrationTestClasses e2eTestClasses -q  →  builds, no errors
./gradlew check --dry-run -q  →  lists :test, :integrationTest, :e2eTest
```

## Findings / diagnosis
- Only duplication is 3 dependency lines (junit bom, assertj, launcher) across the two suites. A shared configure block would be about the same length and harder to read, so it was left.
- The two argument providers differ on purpose: integrationTest declares a classpath task input; e2eTest depends on installDist and resolves the install dir lazily.
- Ordering is clear. Required wiring is kept: shell.classpath, shell.installDir, e2eTest dependsOn installDist with shouldRunAfter(test, integrationTest), check dependsOn both suites.

## Simplicity notes (Ponytail)
- Ladder rung used: rung 1 (nothing needs to exist or change).
- Removed / reused instead of written: nothing added or removed.
- `ponytail:` comments added: none
- Requirements I think are unnecessary (built anyway): none

## Assumptions
- Tests were not run (developer rule).

## Install request (if any; you stop here until it's approved)
- none

## Out of scope / follow-ups
- none

## Hand-off
Next: tester — run per-change levels (unit + integration) to confirm no regression; code is unchanged.
