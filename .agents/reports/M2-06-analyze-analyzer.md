# M2-06 analyze (analyzer)

**Verdict: PASS**

Scope: `src/integrationTest/java/shell/ExternalCommandIT.java` (new, 7 tests, no `src/main` changes).

## Tools and commands
| Tool | Command | Result |
|---|---|---|
| Spotless (palantir-java-format) | `./gradlew --no-daemon --rerun-tasks spotlessCheck` | pass |
| Checkstyle (integration suite) | `./gradlew --no-daemon --rerun-tasks checkstyleIntegrationTest` | pass, 0 errors in `build/reports/checkstyle/integrationTest.xml` |
| javac `-Xlint:all -Werror` + Error Prone | `./gradlew --no-daemon --rerun-tasks compileIntegrationTestJava` | pass, 0 warnings |
| Whitespace check | `grep` for trailing spaces and tabs in the new file | 0 hits |

The first run used cached (UP-TO-DATE) results, so I reran the same tasks with `--rerun-tasks`. No tests were run (`test`, `integrationTest`, `e2eTest` were not invoked).

Note: `compileIntegrationTestJava` is the integration source set. PROJECT.md lists Error Prone only in `compileJava`. Its output showed no warnings for the new file, but I did not confirm that Error Prone is attached to the integration source set.

## Findings
| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| — | all | — | — | No blocking or advisory findings from the configured tools | — |

Blocking (new or worsened): **0**. Advisory (new): **0**. Pre-existing (baseline): unchanged. The baseline had 0 javac warnings, and no new warnings appeared.

## Manual STYLE.md check (advisory)
None. Checked:
- Test naming: `external_quotedArgument_isPassedAsOneArgument` follows the `behavior_condition_result` shape from STYLE.md, with a `snake_case` prefix segment. Consistent with the rule, no change needed.
- File naming: `ExternalCommandIT.java` matches `<Feature>IT.java`.
- Package and folder: `shell` under `src/integrationTest/java/shell/`.
- `@TempDir` and `@Timeout(60)` are used, as the profile requires for real processes.

## Simplicity notes (advisory, review only)
- The `script()` and `env()` helpers are justified: they are used in several tests and keep each test's arrange step short.
- `external_environment_isInheritedByChild` builds its `Map.of` inline because it adds `MY_VAR`. That is correct, not duplication.
- Nothing here should be removed. The tests and their `@Timeout` guards are not simplification targets.

## Ponytail
Review only. No removable code found in the scope. The file uses JDK APIs (`Files`, `Path`) and the existing `ShellProcess` helper. No new abstraction was added.

## Install requests
None.
