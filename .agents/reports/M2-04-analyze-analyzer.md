# M2-04 analyze (analyzer)

**Verdict: PASS** (0 blocking, 0 advisory findings in `src/integrationTest/java/shell/CdIT.java`)

## Tools and commands
Run uncached (`--rerun-tasks`, no tests executed):
- `./gradlew --console=plain --rerun-tasks spotlessCheck checkstyleIntegrationTest compileJava compileIntegrationTestJava`: BUILD SUCCESSFUL. Spotless, Checkstyle, and both compile tasks executed with no warnings.
- Checkstyle report `build/reports/checkstyle/integrationTest.xml`: 0 `<error>` entries.
- Manual STYLE.md checks on CdIT.java: no lines over 120 columns, no tabs, no trailing whitespace. Test names follow `behavior_condition_expectedResult`. `<Feature>IT` naming is correct. Comments explain intent.

Not run: Error Prone and `-Xlint:all -Werror` are part of `compileJava` per PROJECT.md, so they are covered by the successful compile above.

## Findings
| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| — | — | — | — | No findings | — |

## Notes
- The 3 `suspected-bug` tests (CdIT.java:157-191) pin known bugs by design. The characterization file documents them, and they are not lint findings.
- Ponytail review: nothing removable. The helpers and tests are required coverage, so none are flagged.
- Baseline (BASELINE.md): no pre-existing findings were reported for this file. Nothing was made worse.

## Install requests
None.
