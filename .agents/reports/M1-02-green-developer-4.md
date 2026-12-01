# M1-02 · green · developer · attempt 1/3 (report file 4)

**Result:** DONE

## Did
- AC5: made `check` depend on the existing `integrationTest` and `e2eTest` suites (not re-registered).
- Added ordering: e2eTest runs after `test` and `integrationTest` (`shouldRunAfter`).
- No tests run.

## Files changed
- `build.gradle.kts`: added `tasks.check { dependsOn(testing.suites.named("integrationTest"), testing.suites.named("e2eTest")) }`; added `shouldRunAfter(tasks.test, testing.suites.named("integrationTest"))` in the e2eTest `testTask` block.

## Commands run
```
./gradlew check --dry-run  →  lists test, integrationTest, e2eTest (all SKIPPED, dry run)
./gradlew assemble         →  BUILD SUCCESSFUL
```

## Findings / diagnosis
- None.

## Simplicity notes (Ponytail)
- Ladder rung used: 6 (one-line Gradle config)
- Removed / reused instead of written: reused the existing suites and `installDist` wiring
- `ponytail:` comments added: none
- Requirements I think are unnecessary (built anyway): none

## Assumptions
- `shouldRunAfter` goes on the e2eTest task as suggested by the tester.

## Install request (if any; you stop here until it's approved)
- None

## Out of scope / follow-ups
- None

## Hand-off
Next: tester — run per-change levels and confirm AC5.
