# M3-01 analyze: analyzer report

**Verdict: PASS** (0 blocking, 0 new advisory findings from this subtask)

## Tools and commands
| Tool | Command | Result |
|---|---|---|
| Spotless (palantir-java-format) | `./gradlew --offline --rerun-tasks spotlessCheck` | pass |
| Checkstyle, main | `checkstyleMain` (in the same run) | pass, 0 errors (`build/reports/checkstyle/main.xml`) |
| Checkstyle, test | `checkstyleTest` | pass, 0 errors |
| Checkstyle, integrationTest | `checkstyleIntegrationTest` | pass, 0 errors |
| Checkstyle, e2eTest | `checkstyleE2eTest` | pass, 0 errors |
| Error Prone + `-Xlint:all -Werror` | `compileJava` (and the other compile tasks) | pass, no warnings |

Full command: `./gradlew --offline --rerun-tasks spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava`. Exit 0. No tests were run.

## AC3 check (`src/main/java/shell/parse/Tokenizer.java`)
- No `@SuppressWarnings` in the file: PASS (grep).
- No `TODO(M3)` in the file: PASS (grep).
- Braces on every control statement: PASS (read the file; every `if`/`else`/`for` has a block; the single-line `if` in the escape branch is braced).
- One declaration per line: PASS (`inToken`, `inSingle`, `inDouble` each on their own line).
- Checkstyle passes: PASS. `NeedBraces` and `MultipleVariableDeclarations` are enabled in `config/checkstyle/checkstyle.xml` (lines 27-28), and `checkstyleMain` reports 0 errors. `checkstyle.xml` has no per-file suppression for `Tokenizer`.

## Findings
None blocking. Items noted for the record:

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| false positive | n/a | n/a | n/a | No tool findings. Out-of-scope markers remain in `Main.java` (lines 9-11 `TODO`s, 14-15 `TODO(M3)` plus `@SuppressWarnings("DefaultCharset")`, 93-94 `TODO(M3)` plus `@SuppressWarnings("StringSplitter")`). These belong to other subtasks (Main split, `Scanner`/PATH handling) and are not in M3-01's AC3 scope. | none for M3-01 |

## Pre-existing (baseline) comparison
Baseline had 0 javac lint warnings. The current build has 0 warnings and 0 Checkstyle/Spotless errors, so nothing new or worse.

## Ponytail (review only, advisory)
- `Tokenizer.tokenize` is a single-pass state machine with three flags and one builder. It is not over-abstracted, and the JDK covers nothing simpler for quote and escape handling. No removable code found.
- The `inToken` flag is needed to distinguish an empty quoted token (`''`) from no token. Not removable.
- `private Tokenizer() {}` is a utility-class guard. Keep it.
- `Main.java` no longer has a delegate method (the `Main.tokenize` delegate was removed), so there's no indirection left to cut.

## Simplicity notes
None requiring a human decision.

## Note on `UP-TO-DATE` tasks
The first run showed several tasks as `UP-TO-DATE`. I reran with `--rerun-tasks` for the lint and compile tasks, so every result above comes from a fresh execution.
