# M1-02 analyze (analyzer)

Subtask: M1-02 `integrationTest` and `e2eTest` suites
Step: analyze | Level: integration | Kind: new | Mode: subtask (changed files only)
Verdict: **PASS** (0 blocking, 4 advisory, 0 new findings from the baseline)

## Scope
- `build.gradle.kts`
- `src/integrationTest/java/shell/SuiteWiringIT.java`
- `src/integrationTest/java/shell/MainProcessIT.java`
- `src/e2eTest/java/shell/SuiteWiringE2ETest.java`

## Tools and commands run
| Tool | Command | Result |
|---|---|---|
| Gradle compile with warnings | `./gradlew compileIntegrationTestJava compileE2eTestJava --rerun-tasks --warning-mode all` | BUILD SUCCESSFUL; no warnings, no deprecations in output |
| javac lint (`-Xlint:all -Werror`) | `javac -Xlint:all -Xdoclint:none -Werror -d <tmp> -cp build/classes/java/main:<junit-jupiter-api, assertj-core, opentest4j, apiguardian jars from ~/.gradle/caches> src/integrationTest/java/shell/*.java src/e2eTest/java/shell/*.java` | exit 0, no warnings |
| Whitespace / tabs / line length / final newline | `grep -nP '[ \t]+$'`, `grep -nP '\t'`, `awk 'length>120'`, `tail -c1` on the 4 files | clean |
| Wildcard imports | `grep 'import .*\*;'` | none |
| Spotless / Error Prone / Checkstyle | not configured yet (M1-03..05) | n/a |

The `-Xdoclint` check is not applicable: the new test types are package-private and STYLE.md requires Javadoc only on public types and members.

## Findings
| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| advisory | manual (STYLE.md Formatting/Imports) | src/integrationTest/java/shell/MainProcessIT.java:4-6 (usage at ~line 45, 47) | import order / no fully qualified names | `java.io.InputStream` and `java.io.UncheckedIOException` are fully qualified inline while `IOException` is imported | Add imports for `java.io.InputStream` and `java.io.UncheckedIOException` and drop the qualifiers |
| advisory | manual (STYLE.md Language rules: try-with-resources) | src/integrationTest/java/shell/MainProcessIT.java:21-22, 37-38 | resource handling | The stdout/stderr `InputStream`s are read in `CompletableFuture` and never closed; `process.getOutputStream()` is written and closed by hand instead of in try-with-resources | Wrap the stdin write in `try (var stdin = process.getOutputStream())`; close the process streams in `drain` (e.g. try-with-resources inside the supplier). Low risk: the process is destroyed in `finally` |
| advisory | ponytail (review only) | src/integrationTest/java/shell/MainProcessIT.java:37-40 | simplicity | The `drain` helper wraps `readAllBytes` in a `CompletableFuture` with a checked-exception wrapper. It is needed to avoid pipe deadlock, so keep it; the only simplification is inlining the `try` for stdin as noted above | None required |
| advisory | ponytail (review only) | src/e2eTest/java/shell/SuiteWiringE2ETest.java:14-19 | simplicity | The assertion chain `isNotNull` + `endsWith` + `exists` + `isExecutable` is slightly redundant with `exists()` and the path check. It is a wiring check, so it is not a removal candidate; this is a note only | Optional: drop `isNotNull()` (AssertJ `assertThat(Path)` covers it after `Path.of`) |

## False positives / not flagged
- `build.gradle.kts` `inputs.files(...)` / `dependsOn(tasks.installDist)` inside `targets.configureEach`: no deprecation warnings under `--warning-mode all`; the configuration is the documented Gradle `jvm-test-suite` pattern.
- `shouldRunAfter(...)` on the E2E task is ordering only; not a blocking concern.

## Simplicity notes
- Nothing in the subtask needs to be cut. The test scope matches the acceptance criteria. The two wiring tests are the minimum that prove each suite is wired.

## Notes
- Baseline (`.agents/BASELINE.md`): javac lint had 0 warnings; no new blocking-class findings were introduced by M1-02.
- Earlier M1-01 analyzer findings were not re-checked here (out of scope for this subtask).
