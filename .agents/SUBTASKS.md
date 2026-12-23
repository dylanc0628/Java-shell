# Subtasks

Status values: `pending` → `red` → `green` → `refactor` → `analyze` → `audit` → `awaiting-approval` → `document` → `done` | `blocked`
Type values: `unit` | `integration` | `e2e`
Kind values: `new` | `change` (starts with AC0 characterization) | `backfill` (characterization tests only)
Status also includes `characterize` (before `red`) for change/backfill subtasks.

Source: `.agents/PLAN.md` (approved 2026-11-29). Decisions referenced as "decision N" are the resolved open questions in PLAN.md.

## Index
| ID | Title | Kind | Type | Milestone | Risk | Depends on | Status |
|---|---|---|---|---|---|---|---|
| M1-01 | Gradle build, package move, unit suite | change | unit | M1 | normal | — | done |
| M1-02 | `integrationTest` and `e2eTest` suites | new | integration | M1 | normal | M1-01 | done |
| M1-03 | Spotless + palantir-java-format | change | unit | M1 | normal | M1-02 | done |
| M1-04 | Error Prone + `-Xlint:all -Werror` | change | unit | M1 | normal | M1-03 | done |
| M1-05 | Checkstyle | change | unit | M1 | normal | M1-04 | done |
| M1-E1 | E2E smoke through the start script (E1) | new | e2e | M1 | normal | M1-02, M1-05 | done |
| M1-INT | M1 integration: build wiring | new | integration | M1 | normal | M1-01, M1-02, M1-03, M1-04, M1-05, M1-E1 | done |
| M2-01 | Characterize tokenizer | backfill | unit | M2 | normal | M1-INT | done |
| M2-02 | Subprocess harness + characterize REPL loop | backfill | integration | M2 | normal | M1-INT | done |
| M2-03 | Characterize `echo`, `type`, `pwd` | backfill | integration | M2 | normal | M2-02 | done |
| M2-04 | Characterize `cd` | backfill | integration | M2 | normal | M2-02 | done |
| M2-05 | Characterize PATH lookup | backfill | integration | M2 | normal | M2-02 | done |
| M2-06 | Characterize external execution | backfill | integration | M2 | normal | M2-02 | done |
| M2-E2 | E2E navigation and lookup session (E2) | backfill | e2e | M2 | normal | M1-E1, M2-03, M2-04, M2-06 | done |
| M2-E3 | E2E external command with args and cwd (E3) | backfill | e2e | M2 | normal | M1-E1, M2-05, M2-06 | done |
| M2-INT | M2 integration: harness isolation | backfill | integration | M2 | normal | M2-01, M2-02, M2-03, M2-04, M2-05, M2-06, M2-E2, M2-E3 | done |
| M3-01 | Extract `Tokenizer` | change | unit | M3 | normal | M2-INT | done |
| M3-02 | Extract `PathResolver` | change | unit | M3 | high | M2-INT | done |
| M3-03 | `ShellState`, `Io`, `Command` | new | unit | M3 | normal | M2-INT | done |
| M3-04 | `EchoCommand`, `PwdCommand`, `ExitCommand` | change | unit | M3 | normal | M3-03 | done |
| M3-05 | `CdCommand` | change | unit | M3 | high | M3-03 | done |
| M3-06 | `TypeCommand` + `Builtins` registry | change | unit | M3 | normal | M3-02, M3-04, M3-05 | done |
| M3-07 | `Parser` + command records | new | unit | M3 | normal | M3-01 | done |
| M3-08 | `Executor` | change | integration | M3 | high | M3-06, M3-07 | done |
| M3-09 | `Shell` REPL + thin `Main` | change | unit | M3 | normal | M3-08 | done |
| M3-INT | M3 integration: wiring of the split classes | new | integration | M3 | high | M3-01, M3-02, M3-03, M3-04, M3-05, M3-06, M3-07, M3-08, M3-09 | done |
| M4-01 | Blank lines re-prompt | change | unit | M4 | normal | M3-INT | done |
| M4-02 | EOF ends the shell with status 0 | change | unit | M4 | normal | M4-01 | pending |
| M4-03 | Builtin and shell errors on stderr | change | unit | M4 | normal | M3-INT | pending |
| M4-04 | `type` with no argument | change | unit | M4 | normal | M3-INT | pending |
| M4-05 | `cd` with no argument / `HOME` unset | change | unit | M4 | high | M4-03 | pending |
| M4-06 | Command names containing `/` | change | integration | M4 | high | M3-INT, M4-03 | pending |
| M4-E4 | E2E blank lines, missing args, EOF (E4) | new | e2e | M4 | normal | M4-01, M4-02, M4-04, M4-05 | pending |
| M4-E5 | E2E errors on stderr (E5) | new | e2e | M4 | normal | M4-03 | pending |
| M4-INT | M4 integration: error streams, EOF, command paths | new | integration | M4 | high | M4-01, M4-02, M4-03, M4-04, M4-05, M4-06, M4-E4, M4-E5 | pending |
| M5-01 | Tokenizer emits redirection operators | change | unit | M5 | high | M4-INT | pending |
| M5-02 | Parser builds redirections; syntax errors | change | unit | M5 | high | M5-01 | pending |
| M5-03 | Redirection for builtins | change | integration | M5 | high | M5-02 | pending |
| M5-04 | Redirection for external commands | change | integration | M5 | high | M5-03 | pending |
| M5-E6 | E2E redirection operators (E6) | new | e2e | M5 | high | M5-03, M5-04 | pending |
| M5-E7 | E2E redirection after `cd` (E7) | new | e2e | M5 | high | M5-03 | pending |
| M5-INT | M5 integration: redirection end to end | new | integration | M5 | high | M5-01, M5-02, M5-03, M5-04, M5-E6, M5-E7 | pending |
| M6-01 | Tokenizer emits `|` | change | unit | M6 | high | M5-INT | pending |
| M6-02 | Parser builds pipelines; empty-segment errors | change | unit | M6 | high | M6-01 | pending |
| M6-03 | External-only pipelines | change | integration | M6 | high | M6-02 | pending |
| M6-04 | Builtins in any pipeline position | change | integration | M6 | high | M6-03 | pending |
| M6-05 | `cd`/`exit` in a pipeline don't affect the shell | change | integration | M6 | high | M6-04 | pending |
| M6-E8 | E2E pipelines with builtins (E8) | new | e2e | M6 | high | M6-04 | pending |
| M6-E9 | E2E pipeline with redirection (E9) | new | e2e | M6 | high | M6-03 | pending |
| M6-INT | M6 integration: pipelines end to end | new | integration | M6 | high | M6-01, M6-02, M6-03, M6-04, M6-05, M6-E8, M6-E9 | pending |

## Milestone gates
| Milestone | Status (pending / passed / failed) | Unit | Integration | E2E |
|---|---|---|---|---|
| M1 | passed | 1/1 | 2/2 | 5/5 |
| M2 | passed | 31/31 | 62/62 | 7/7 |
| M3 | passed | 103/103 | 85/85 | 7/7 |
| M4 | pending | | | |
| M5 | pending | | | |
| M6 | pending | | | |

## Regression runs
Full suite (all levels, cache bypassed) at the end of every subtask. Durations in seconds.

| Subtask | Date | Result | Unit | Integration | E2E | Unit (s) | Integration (s) | E2E (s) | Total wall clock (s) |
|---|---|---|---|---|---|---|---|---|---|
| M2-01 | 2026-12-01 | pass | 31/31 | 2/2 | 5/5 | 0.1 | 0.1 | 7.2 | 12.2 |
| M2-02 | 2026-12-01 | pass | 31/31 | 13/13 | 5/5 | 0.1 | 3.5 | 7.2 | 15.9 |
| M2-03 | 2026-12-01 | pass | 31/31 | 24/24 | 5/5 | 0.1 | 4.0 | 7.2 | 16.0 |
| M2-04 | 2026-12-01 | pass | 31/31 | 39/39 | 5/5 | 0.1 | 4.7 | 7.2 | 16.8 |
| M2-05 | 2026-12-01 | pass | 31/31 | 52/52 | 5/5 | 0.1 | 5.2 | 7.2 | 17.2 |
| M2-06 | 2026-12-01 | pass | 31/31 | 59/59 | 5/5 | 0.1 | 5.6 | 7.2 | 19.7 |
| M2-E2 | 2026-12-01 | pass | 31/31 | 59/59 | 6/6 | 0.1 | 5.6 | 7.3 | 18.3 |
| M2-E3 | 2026-12-01 | pass | 31/31 | 59/59 | 7/7 | 0.1 | 5.6 | 7.3 | 18.2 |
| M2-INT | 2026-12-01 | pass | 31/31 | 62/62 | 7/7 | 0.3 | 5.9 | 7.4 | 19.6 |
| M3-01 | 2026-12-01 | pass | 31/31 | 62/62 | 7/7 | 0.1 | 5.9 | 7.4 | 19.3 |
| M3-02 | 2026-12-21 | pass | 46/46 | 69/69 | 7/7 | 0.1 | 6.0 | 7.3 | 24.9 |
| M3-03 | 2026-12-22 | pass | 50/50 | 69/69 | 7/7 | 0.0 | 0.0 | 0.0 | 4.9 |
| M3-04 | 2026-12-22 | pass | 57/57 | 69/69 | 7/7 | 0.0 | 0.0 | 0.0 | 4.9 |
| M3-05 | 2026-12-22 | pass | 71/71 | 69/69 | 7/7 | 0.0 | 0.0 | 0.0 | 5.1 |
| M3-06 | 2026-12-22 | pass | 88/88 | 69/69 | 7/7 | 0.0 | 0.0 | 0.0 | 5.0 |
| M3-07 | 2026-12-23 | pass | 94/94 | 69/69 | 7/7 | 0.0 | 0.0 | 0.0 | 6.3 |
| M3-08 | 2026-12-23 | pass | 95/95 | 81/81 | 7/7 | 0.0 | 0.0 | 7.4 | 13.6 |
| M3-09 | 2026-12-23 | pass | 103/103 | 81/81 | 7/7 | 0.0 | 0.0 | 7.4 | 12.2 |
| M3-INT | 2026-12-23 | pass | 103/103 | 85/85 | 7/7 | 0.3 | 6.8 | 7.6 | 16.0 |
| M4-01 | 2026-12-23 | pass | 105/105 | 85/85 | 7/7 | 0.0 | 0.0 | 7.4 | 12.4 |

## Shared test conventions
These apply to every subtask below; individual subtasks only add to them.
- **Subprocess harness (integration, from M2-02):** `src/integrationTest/java/shell/support/ShellProcess.java` starts `<java.home>/bin/java -cp ${shell.classpath} shell.Main` (system property set by M1-02). The child env is **cleared** and only gets the `PATH`/`HOME`/other vars the test sets (`HOME` may be absent). The cwd is a `@TempDir`. The harness writes stdin, closes it, drains stdout and stderr concurrently, waits with a timeout (on timeout: `destroyForcibly` and fail), and returns stdout, stderr and the exit code.
- **Start-script launcher (E2E, from M1-E1):** `src/e2eTest/java/shell/support/InstalledShell.java` runs `${shell.installDir}/bin/java-shell` the same way. It must set `JAVA_HOME` to the test JVM's `java.home`: the Gradle start script needs `JAVA_HOME` or `java` on `PATH`, and the JDK (SDKMAN) isn't in `/bin:/usr/bin`. `PATH` = temp helper dir + `/bin:/usr/bin`; `HOME` = a temp dir.
- **Helper scripts:** `#!/bin/sh` files written into a `@TempDir` bin dir and made executable. To observe external output in-process (where `inheritIO` output can't be captured), the helpers write to files.
- **Paths:** compare dirs with `toRealPath()` (macOS `/tmp` is a symlink).
- **Crash pins (`characterization: suspected bug`):** assert the exception class name on stderr and exit code 1, never line numbers (M3 moves the code). Tag them `@Tag("suspected-bug")` so M4 can find them.
- **Pipelines/processes:** every test that starts a process or a pipeline has `@Timeout`.
- **Red for build/tooling subtasks (M1):** before the build or task exists, the red state is the missing task/build (e.g. `./gradlew` not found, `Task 'spotlessCheck' not found`). Criteria about build wiring are checked by the tester with the Gradle command named in the criterion (`--dry-run`, test reports); these are the automated checks for those criteria.

---

## M1-01: Gradle build, package move, unit suite
- **Kind:** change
- **Type:** unit
- **Milestone:** M1
- **Risk:** normal (build config and a mechanical move; no runtime logic changes)
- **Depends on:** —
- **Files (expected):** `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties`, `.gitignore`, `src/main/java/shell/Main.java` (moved from `src/Main.java`); deleted: `src/Main.java`, `src/Main.class`; test: `src/test/java/shell/MainTokenizeSmokeTest.java`
- **Description:** Introduce the Gradle wrapper (Kotlin DSL, `application` plugin, main class `shell.Main`, application name `java-shell`, Java 25 toolchain) and the default `test` suite with JUnit 5 + AssertJ. Move the source to package `shell` with no other change.

**Acceptance criteria**
- [x] AC0: current behavior pinned (decision 1): the baseline smoke transcript (`.agents/reports/baseline-tester.md`: the main script plus the four crash cases) re-run against `build/install/java-shell/bin/java-shell` gives the same stdout, the same stderr class (empty, or a stack trace with the same exception type) and the same exit codes as the baseline. The tester runs it as a script and records the result.
- [x] AC1: `./gradlew test` (wrapper 9.8.0, Java 25 toolchain) compiles and runs a JUnit 5 + AssertJ test that calls `shell.Main.tokenize("echo hi")` and gets `[echo, hi]`.
- [x] AC2: `./gradlew installDist` produces `build/install/java-shell/bin/java-shell`, which starts `shell.Main` (proved by the AC0 run).
- [x] AC3: `src/Main.java` and `src/Main.class` no longer exist; `src/main/java/shell/Main.java` differs from the old file only in its `package` line (tester: `diff` ignoring that line).
- [x] AC4: `.gitignore` ignores `build/` and `.gradle/` and does not ignore `gradle/wrapper/gradle-wrapper.jar` (tester: read-only `git check-ignore`).

**Install requests (developer files them one at a time, in this order; see PLAN.md `Proposed dependencies`)**
1. Gradle wrapper: `gradle wrapper --gradle-version 9.8.0` with the installed system Gradle (dev tool).
2. JUnit Jupiter BOM + `junit-jupiter` + `junit-platform-launcher` (`testRuntimeOnly`), latest stable 5.x, as version catalog entries (test dep).
3. AssertJ `assertj-core`, latest stable, as a version catalog entry (test dep).
- Only if Gradle can't auto-detect the installed JDK 25: a separate request for the Foojay toolchain resolver.

**Notes / assumptions**
- Red: the tester writes `MainTokenizeSmokeTest` first; it is red because no build exists.
- No formatting yet (M1-03), no lint yet (M1-04, M1-05).

**Status:** done
**Attempts (current red test):** 1/3

---

## M1-02: `integrationTest` and `e2eTest` suites
- **Kind:** new
- **Type:** integration
- **Milestone:** M1
- **Risk:** normal (build config only)
- **Depends on:** M1-01
- **Files (expected):** `build.gradle.kts`; tests: `src/integrationTest/java/shell/SuiteWiringIT.java`, `src/e2eTest/java/shell/SuiteWiringE2ETest.java`
- **Description:** Add the two extra suites with the `jvm-test-suite` plugin and give them what the M2 harness and the E2E launcher need.

**Acceptance criteria**
- [x] AC1: `./gradlew integrationTest` runs the JUnit 5 + AssertJ tests in `src/integrationTest/java`, which can reference `shell.Main`.
- [x] AC2: integration tests receive the main runtime classpath in system property `shell.classpath`; a test that runs `<java.home>/bin/java -cp ${shell.classpath} shell.Main` with stdin `exit\n` sees exit code 0 and stdout `$ `.
- [x] AC3: `./gradlew e2eTest` runs `installDist` first, and its tests receive system property `shell.installDir` pointing at `build/install/java-shell`, where `bin/java-shell` exists and is executable.
- [x] AC4: each suite runs only its own tests: the `test` report holds no IT/E2E class, the `integrationTest` report no unit/E2E class.
- [x] AC5: `./gradlew check --dry-run` lists `test`, `integrationTest` and `e2eTest`.
- [x] AC6: `./gradlew assemble testClasses integrationTestClasses e2eTestClasses` compiles all four source sets and runs no test task.

**Notes / assumptions**
- No install request: `jvm-test-suite` is a core plugin; JUnit/AssertJ were approved in M1-01.
- Suggested: `e2eTest` `shouldRunAfter(test, integrationTest)`.

**Status:** done
**Attempts (current red test):** 0/3

---

## M1-03: Spotless + palantir-java-format
- **Kind:** change
- **Type:** unit
- **Milestone:** M1
- **Risk:** normal (formatting only)
- **Depends on:** M1-02
- **Files (expected):** `gradle/libs.versions.toml`, `build.gradle.kts`, `src/main/java/shell/Main.java` (the `spotlessApply` result only)
- **Description:** Wire Spotless with palantir-java-format (4-space indent, 120 columns, per STYLE.md) and apply it once.

**Acceptance criteria**
- [x] AC0: current behavior pinned by the M1-01 and M1-02 tests plus a re-run of the baseline smoke transcript after the reformat; all unchanged.
- [x] AC1: `./gradlew spotlessCheck` passes for the Java sources of all four source sets.
- [x] AC2: `spotlessCheck` fails on a misformatted Java file (tester proves it with a temporary misformatted test file, then removes it).
- [x] AC3: the only change to `Main.java` is the `spotlessApply` result (whitespace and line wrapping); a whitespace-insensitive diff shows no token changes.
- [x] AC4: `./gradlew spotlessCheck --dry-run` lists no test task.

**Install requests**
1. Spotless Gradle plugin `com.diffplug.spotless` + palantir-java-format, latest stable, as version catalog entries (dev tool).

**Notes / assumptions**
- Gradle Kotlin scripts aren't formatted (that would need ktlint, which isn't approved).

**Status:** done
**Attempts (current red test):** 1/3

---

## M1-04: Error Prone + `-Xlint:all -Werror`
- **Kind:** change
- **Type:** unit
- **Milestone:** M1
- **Risk:** normal (build config; source edits limited to suppressions)
- **Depends on:** M1-03
- **Files (expected):** `gradle/libs.versions.toml`, `build.gradle.kts`, `src/main/java/shell/Main.java` (suppressions only)
- **Description:** Run Error Prone and strict javac lint on every compile task. Existing-code findings are suppressed, not fixed (decision 2).

**Acceptance criteria**
- [x] AC0: current behavior pinned, as in M1-03 AC0.
- [x] AC1: every `JavaCompile` task (main and the three test source sets) runs Error Prone and uses `-Xlint:all -Werror`; `./gradlew compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava --rerun-tasks` passes, and `--info` shows Error Prone active.
- [x] AC2: each finding on the existing code is suppressed with the narrowest `@SuppressWarnings("<CheckName>")` (method or local variable, never the class) and a `// TODO(M3): <reason>` comment; there are no other source edits. Expected: `DefaultCharset` (`new Scanner(System.in)`) and `StringSplitter` (`pathEnv.split`); the developer reports the actual list.
- [x] AC3: an Error Prone ERROR fails the build (tester proves it with a temporary test file containing, e.g., `new IllegalStateException();` as a statement (`DeadException`), then removes it).

**Install requests**
1. Error Prone Gradle plugin `net.ltgt.errorprone` + `com.google.errorprone:error_prone_core`, latest stable that supports JDK 25, as version catalog entries (dev tool).

**Notes / assumptions**
- If Error Prone needs extra JVM flags on JDK 25, the developer adds them in `build.gradle.kts`; that needs no new install request.

**Status:** done
**Attempts (current red test):** 1/3

---

## M1-05: Checkstyle
- **Kind:** change
- **Type:** unit
- **Milestone:** M1
- **Risk:** normal (build config; source edits limited to suppressions)
- **Depends on:** M1-04
- **Files (expected):** `config/checkstyle/checkstyle.xml`, `build.gradle.kts`, `gradle/libs.versions.toml`, `src/main/java/shell/Main.java` (suppressions only)
- **Description:** Add Checkstyle with a config that matches STYLE.md and doesn't conflict with palantir formatting.

**Acceptance criteria**
- [x] AC0: current behavior pinned, as in M1-03 AC0.
- [x] AC1: `./gradlew checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest` passes with 0 violations, and any violation fails the task (`maxWarnings = 0`, failures not ignored).
- [x] AC2: `config/checkstyle/checkstyle.xml` checks the STYLE.md naming table, no wildcard imports, `NeedBraces`, one top-level type per file and `MultipleVariableDeclarations`. It has no indentation, line-length or whitespace rule that fights palantir (proof: files fresh from `spotlessApply` pass Checkstyle).
- [x] AC3: existing-code findings are suppressed narrowly (`@SuppressWarnings("checkstyle:<Check>")` via `SuppressWarningsHolder` + `SuppressWarningsFilter`), each with a `// TODO(M3): <reason>` comment. Expected: `NeedBraces` and `MultipleVariableDeclarations` in `tokenize`.
- [x] AC4: a violation fails the build (tester proves it with a temporary test file using a wildcard import, then removes it).

**Install requests**
1. Checkstyle tool version `com.puppycrawl.tools:checkstyle`, latest stable, as a version catalog entry (dev tool; the Gradle `checkstyle` plugin is core).

**Notes / assumptions**
- PROJECT.md's lint command lists only `checkstyleMain checkstyleTest`. The orchestrator may want to add `checkstyleIntegrationTest checkstyleE2eTest` there.

**Status:** done
**Attempts (current red test):** 1/3

---

## M1-E1: E2E smoke through the start script (E1)
- **Kind:** new
- **Type:** e2e
- **Milestone:** M1
- **Risk:** normal (test-only; no source changes expected)
- **Depends on:** M1-02, M1-05
- **Files (expected):** `src/e2eTest/java/shell/support/InstalledShell.java`, `src/e2eTest/java/shell/SmokeE2ETest.java`
- **Description:** First E2E scenario plus the reusable start-script launcher (see Shared test conventions).

**Acceptance criteria**
- [x] AC1 (E1): given the installed shell, when stdin is `echo hi\nexit\n`, then stdout is exactly `$ hi\n$ `, stderr is empty, and the exit code is 0.
- [x] AC2: the launcher sets the child env explicitly (`JAVA_HOME`, `PATH`, `HOME` only) and fails with a clear message instead of hanging when the shell doesn't exit within its timeout.

**Notes / assumptions**
- `already green` is expected once M1-02 exists.

**Status:** done
**Attempts (current red test):** 0/3

---

## M1-INT: M1 integration: build wiring
- **Kind:** new
- **Type:** integration
- **Milestone:** M1
- **Risk:** normal (build config)
- **Depends on:** M1-01, M1-02, M1-03, M1-04, M1-05, M1-E1
- **Files (expected):** `build.gradle.kts` (only if a criterion fails); tests: none new expected
- **Description:** Verify the M1 integration points from PLAN.md: suites isolated, `e2eTest` wired to `installDist`, `check` complete, lint tasks don't run tests.

**Acceptance criteria**
- [x] AC1: `./gradlew test integrationTest e2eTest --rerun` passes, and each suite's report holds only its own test classes.
- [x] AC2: `./gradlew spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava --dry-run` lists no `test`, `integrationTest` or `e2eTest` task.
- [x] AC3: `./gradlew check --dry-run` lists the three test tasks, `spotlessCheck` and the four Checkstyle tasks.
- [x] AC4: after `./gradlew clean`, `./gradlew e2eTest` builds the install dir itself and passes.

**Notes / assumptions**
- Expected `already green`; failures go to the developer as build fixes.

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-01: Characterize tokenizer
- **Kind:** backfill
- **Type:** unit
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M1-INT
- **Files (expected):** `src/test/java/shell/MainTokenizeTest.java`
- **Description:** Table-driven (`@ParameterizedTest`) pins of `shell.Main.tokenize`. M3-01 moves the cases to `TokenizerTest`; M5-01 migrates them to tokens.

**Acceptance criteria**
- [x] AC1: whitespace: `echo hello   world` → `[echo, hello, world]`; leading/trailing spaces and tabs are ignored; `""` → `[]`; `"   "` → `[]`.
- [x] AC2: single quotes keep everything literally: `'a  b'` → `[a  b]`, `'a\b'` → `[a\b]`, `'a"b'` → `[a"b]`.
- [x] AC3: double quotes keep spaces; `\"`, `\\`, `\$`, `` \` `` drop the backslash; any other `\x` keeps both characters (`"a\nb"` → `[a\nb]`); `'` is literal inside.
- [x] AC4: a backslash outside quotes escapes the next character, including space and quotes (`a\ b` → `[a b]`, `\'` → `[']`); a trailing lone backslash adds nothing but still makes a token (`a\` → `[a]`, `\` → `[""]`).
- [x] AC5: adjacent parts join into one word (`'a'"b"c` → `[abc]`, `a' 'b` → `[a b]`); empty quotes make an empty word (`echo ''` → `[echo, ""]`, `""` → `[""]`).
- [x] AC6: unterminated quotes are accepted silently: `'abc` → `[abc]`, `echo "a b` → `[echo, a b]`.
- [x] AC7: operator characters are ordinary word characters today: `echo a>f` → `[echo, a>f]`, `a | b` → `[a, |, b]`, `a|b` → `[a|b]`, `2>` → `[2>]`.

**Notes / assumptions**
- Expected values come from reading the code. If a run disagrees, the observed behavior is pinned and the difference reported.

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-02: Subprocess harness + characterize REPL loop
- **Kind:** backfill
- **Type:** integration
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M1-INT
- **Files (expected):** `src/integrationTest/java/shell/support/ShellProcess.java`, `src/integrationTest/java/shell/ReplIT.java`
- **Description:** Build the subprocess harness (Shared test conventions, decision 3) and pin the prompt, `exit` and crash behavior of the loop.

**Acceptance criteria**
- [x] AC1: `$ ` is written with no newline before each line is read: stdin `exit\n` → stdout `$ `; `echo a\necho b\nexit\n` → `$ a\n$ b\n$ `.
- [x] AC2: `exit` ends the shell with code 0 and empty stderr; later lines don't run (`exit\necho no\n` → stdout `$ `); `exit 3` also exits with 0.
- [x] AC3 (suspected bug): an empty line → stderr has an `IndexOutOfBoundsException` stack trace, exit code 1, stdout `$ `.
- [x] AC4 (suspected bug): a whitespace-only line behaves like AC3.
- [x] AC5 (suspected bug): EOF without `exit` (`echo hi\n`, then stdin closed) → stdout `$ hi\n$ `, stderr has `NoSuchElementException`, exit code 1.
- [x] AC6: a last line without a trailing newline still runs: `echo hi` then EOF → `hi` is printed before the AC5 crash.
- [x] AC7: the harness passes only the env it's given: with `PATH` = an empty temp dir and `HOME` absent, `type ls` prints `ls: not found`; a shell that doesn't exit is killed at the timeout and the test fails.

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-03: Characterize `echo`, `type`, `pwd`
- **Kind:** backfill
- **Type:** integration
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M2-02
- **Files (expected):** `src/integrationTest/java/shell/BuiltinsIT.java`

**Acceptance criteria**
- [x] AC1: `echo` → `\n`; `echo hello   world` → `hello world\n`; `echo 'a  b' "c\"d"` → `a  b c"d\n`; `echo a '' b` → `a  b\n`.
- [x] AC2: `type echo|exit|type|pwd|cd` → `<name> is a shell builtin` on stdout.
- [x] AC3: `type hello` with an executable `hello` in a `PATH` dir → `hello is <absolute path>` on stdout.
- [x] AC4: `type nosuch` → `nosuch: not found` on **stdout**, stderr empty.
- [x] AC5: only the first argument counts: `type echo extra` → only `echo is a shell builtin`.
- [x] AC6 (suspected bug): `type` with no argument → `IndexOutOfBoundsException` on stderr, exit 1.
- [x] AC7: the first `pwd` prints the JVM's working dir as given (`user.dir`, not canonicalized); `pwd x` prints the same.

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-04: Characterize `cd`
- **Kind:** backfill
- **Type:** integration
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M2-02
- **Files (expected):** `src/integrationTest/java/shell/CdIT.java`

**Acceptance criteria**
- [x] AC1: `cd <absolute dir>` prints nothing; then `pwd` prints its canonical path.
- [x] AC2: relative paths resolve against the shell's current dir: `cd sub` → `<start>/sub`; `cd ..` → the canonical parent; `cd sub/../sub/.` → the canonical `sub`.
- [x] AC3: symlinks are resolved: `cd link` (link → `real`) then `pwd` prints the path of `real`.
- [x] AC4: with `HOME` set: `cd ~` → canonical `HOME`; `cd ~/x` → `HOME/x`; `cd ~x` is a plain relative path (`cd: ~x: No such file or directory` when it doesn't exist).
- [x] AC5: a missing dir or a regular file → `cd: <arg>: No such file or directory` on **stdout**, dir unchanged; for `cd ~/nosuch` the message shows the expanded path (`cd: <HOME>/nosuch: …`).
- [x] AC6: only the first argument counts: `cd sub other` → `sub`.
- [x] AC7 (suspected bug): `cd` with no argument → `IndexOutOfBoundsException`, exit 1.
- [x] AC8 (suspected bug): `HOME` unset: `cd ~` → `NullPointerException` stack trace, exit 1; `cd ~/x` → expected from the code: `cd: null/x: No such file or directory` on stdout, no crash. Pin what is observed.

**Notes / assumptions**
- The `IOException` branch (`<arg> failed to execute`) can't be triggered reliably and isn't pinned.

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-05: Characterize PATH lookup
- **Kind:** backfill
- **Type:** integration
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M2-02
- **Files (expected):** `src/integrationTest/java/shell/PathLookupIT.java`
- **Description:** Pin `findPath` through `type` and execution (it reads the real `PATH`, so it can only be controlled at process level).

**Acceptance criteria**
- [ ] AC1: with two `PATH` dirs both holding `hello`, `type hello` and running `hello` both use the first dir.
- [ ] AC2: a non-executable regular file and a directory named `hello` are skipped (a later dir wins, or `not found`).
- [ ] AC3: `PATH` unset → `type ls` → `ls: not found`; `ls` → `ls: command not found`.
- [x] AC4: empty `PATH` entries (leading `:`, `a::b`, trailing `:`) don't find an executable in the shell's working dir. From the code, `new File("", cmd)` resolves against `/`, not the cwd as PLAN.md assumed. Pin what is observed.
- [ ] AC5: names with `/` are joined to each `PATH` dir: `type ./hello` with `hello` only in the cwd → `./hello: not found`; `type /bin/sh` → `/bin/sh: not found` unless `<PATH dir>/bin/sh` exists; `/bin/sh -c true` → `/bin/sh: command not found`. Pin as `characterization: suspected bug`; fixed in M4-06 (decision 9).

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-06: Characterize external execution
- **Kind:** backfill
- **Type:** integration
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M2-02
- **Files (expected):** `src/integrationTest/java/shell/ExternalCommandIT.java`

**Acceptance criteria**
- [x] AC1: arguments are passed exactly: `hello 'a b' c` → the helper receives 2 args, `a b` and `c`.
- [x] AC2: after `cd sub`, the external command runs in canonical `sub` (the helper prints `pwd`).
- [x] AC3: the child's stdout and stderr appear on the shell's stdout and stderr (`inheritIO`), between the prompts: stdout `$ <child out>$ `.
- [x] AC4: the child inherits the shell's environment (a variable set by the harness is visible to the helper).
- [x] AC5: the exit code is ignored: a helper that runs `exit 7` → the shell continues and exits 0 on `exit`.
- [x] AC6: `nosuch` → `nosuch: command not found` on **stdout**.
- [x] AC7: an executable with a bad interpreter (`#!/nonexistent/interp`) → `<name>: failed to execute` on **stdout**, and the shell continues.

**Notes / assumptions**
- The child's stdin behavior isn't pinned (it shares the shell's stdin with `Scanner`'s read-ahead buffer, so the result isn't deterministic).

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-E2: E2E navigation and lookup session (E2)
- **Kind:** backfill
- **Type:** e2e
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M1-E1, M2-03, M2-04, M2-06
- **Files (expected):** `src/e2eTest/java/shell/NavigationE2ETest.java`

**Acceptance criteria**
- [x] AC1 (E2): given a temp dir with subdirectory `sub`, when the session runs `pwd`, `cd sub`, `pwd`, `cd ..`, `type echo`, `type nosuch`, `nosuch`, `exit`, then stdout shows the canonical dirs, `echo is a shell builtin`, `nosuch: not found` and `nosuch: command not found` (on **stdout**, as today), and the exit code is 0.

**Notes / assumptions**
- M4-03 updates the stream expectations in this test.

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-E3: E2E external command with args and cwd (E3)
- **Kind:** backfill
- **Type:** e2e
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M1-E1, M2-05, M2-06
- **Files (expected):** `src/e2eTest/java/shell/ExternalCommandE2ETest.java`

**Acceptance criteria**
- [x] AC1 (E3): given a helper `hello` on `PATH` that prints its args and `$PWD`, when the session runs `cd sub`, `hello 'a b' c`, `type hello`, `exit`, then the output shows the args `a b` and `c` and the `sub` dir, and `type` prints `hello is <absolute path>`.

**Notes / assumptions**
- `$PWD` comes from the child's environment, which the shell doesn't update on `cd`. The helper should print `pwd` (the real cwd) to show `sub`; also report what `$PWD` shows.

**Status:** done
**Attempts (current red test):** 0/3

---

## M2-INT: M2 integration: harness isolation
- **Kind:** backfill
- **Type:** integration
- **Milestone:** M2
- **Risk:** normal (tests only, no source changes)
- **Depends on:** M2-01, M2-02, M2-03, M2-04, M2-05, M2-06, M2-E2, M2-E3
- **Files (expected):** `src/integrationTest/java/shell/HarnessIT.java`
- **Description:** M2 integration point: the harness controls `PATH`, `HOME` and cwd and captures stdout, stderr and the exit code; no test depends on the developer's real environment.

**Acceptance criteria**
- [ ] AC1: a helper that prints `$PATH`, `$HOME` and `pwd` shows exactly the values the test set (`HOME` absent → empty).
- [ ] AC2: stdout and stderr are captured separately and completely when a helper writes 1 MiB to each, with no hang (concurrent drain), within the timeout.
- [ ] AC3: no test in `src/integrationTest` or `src/e2eTest` reads `System.getenv("HOME")`, `System.getenv("PATH")` or `user.home` (verified by search).
- [ ] AC4: every suspected-bug pin carries `@Tag("suspected-bug")`, and `./gradlew test integrationTest` passes.

**Status:** done
**Attempts (current red test):** 0/3

---

## M3-01: Extract `Tokenizer`
- **Kind:** change
- **Type:** unit
- **Milestone:** M3
- **Risk:** normal (same parsing logic moved under pinned tests; no new behavior)
- **Depends on:** M2-INT
- **Files (expected):** `src/main/java/shell/parse/Tokenizer.java`, `src/main/java/shell/Main.java`; tests: `src/test/java/shell/parse/TokenizerTest.java` (cases from `MainTokenizeTest` and `MainTokenizeSmokeTest`)

**Acceptance criteria**
- [x] AC0: current behavior of `Main.tokenize` pinned by M2-01 (passes before the change).
- [x] AC1: `Tokenizer.tokenize(String)` returns the same `List<String>` for every M2-01 case; the cases move to `TokenizerTest` with none dropped.
- [x] AC2: `Main` has no tokenizing code left and calls `Tokenizer`; every M2 integration test passes unchanged.
- [x] AC3: the M1 `NeedBraces`/`MultipleVariableDeclarations` suppressions in the tokenizer are gone (braces everywhere, one declaration per line) and Checkstyle passes.

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-02: Extract `PathResolver`
- **Kind:** change
- **Type:** unit
- **Milestone:** M3
- **Risk:** high (file-system lookups driven by `PATH` and user input; decides which executable runs)
- **Depends on:** M2-INT
- **Files (expected):** `src/main/java/shell/PathResolver.java`, `src/main/java/shell/Main.java`; tests: `src/test/java/shell/PathResolverTest.java` (`@TempDir`)

**Acceptance criteria**
- [x] AC0: current PATH lookup pinned by M2-05 and the `type` tests in M2-03.
- [x] AC1: `new PathResolver(pathValue).find(cmd)` returns the first executable regular file in `PATH` order, as an absolute `Path`.
- [x] AC2: non-executable files and directories are skipped; `Optional.empty()` when nothing matches.
- [x] AC3: a `null` or empty `PATH` value returns `Optional.empty()`.
- [x] AC4: empty `PATH` entries and names containing `/` give the same results M2-05 pinned. `Path.resolve` treats an absolute or empty part differently from `new File(dir, cmd)`; any difference is a behavior change and goes to the human.
- [x] AC5: the path printed by `type` is byte-identical to the old `File.getAbsolutePath()` string (M2 tests pass unchanged).
- [x] AC6: the M1 `StringSplitter` suppression is removed, the `String.split` semantics are kept (empty entries kept except trailing ones), and `compileJava` passes.

**Notes / assumptions**
- Until M3-08, `Main` builds it with `System.getenv("PATH")`.
- Human decision (2026-12-01): a whole `PATH` value of `""` finds nothing (AC3), a deliberate change from the old `findPath`, which resolved it against `/`. Empty entries inside a non-empty `PATH` keep resolving against `/` (AC4). Pin the new behavior with an integration test.
- Human decision (2026-12-01, audit finding): a candidate whose absolute path can't be converted to a `Path` (`InvalidPathException`, e.g. an unmappable character) is treated as no match and the search continues; `type` then reports `not found` and the shell survives. The old `java.io.File` `?`-substitution match is deliberately not kept.

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-03: `ShellState`, `Io`, `Command`
- **Kind:** new
- **Type:** unit
- **Milestone:** M3
- **Risk:** normal (plain value/state types; no I/O)
- **Depends on:** M2-INT
- **Files (expected):** `src/main/java/shell/ShellState.java`, `src/main/java/shell/Io.java`, `src/main/java/shell/command/Command.java`; tests: `src/test/java/shell/ShellStateTest.java`

**Acceptance criteria**
- [x] AC1: `new ShellState(dir, env).currentDir()` returns `dir`; after `changeDir(d)` it returns `d`.
- [x] AC2: `env("PATH")` returns the map's value and `Optional.empty()` for an absent name; the map is copied (later changes to the caller's map have no effect).
- [x] AC3: `exitRequested()` is false at first and true after `requestExit()`.

**Notes / assumptions**
- `Command.run(List<String> args, ShellState state, Io io)`: `args.get(0)` is the command name, as in today's list. `Io` is the record from PLAN.md. Both are exercised by M3-04 onward.

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-04: `EchoCommand`, `PwdCommand`, `ExitCommand`
- **Kind:** change
- **Type:** unit
- **Milestone:** M3
- **Risk:** normal (no I/O beyond the given streams)
- **Depends on:** M3-03
- **Files (expected):** `src/main/java/shell/command/EchoCommand.java`, `PwdCommand.java`, `ExitCommand.java`, `src/main/java/shell/Main.java`; tests: `src/test/java/shell/command/EchoCommandTest.java`, `PwdCommandTest.java`, `ExitCommandTest.java`

**Acceptance criteria**
- [x] AC0: current behavior pinned by M2-02 (`exit`) and M2-03 (`echo`, `pwd`).
- [x] AC1: `echo` writes `args[1..]` joined by one space, plus `\n`, to `io.out()`; `[echo]` → `\n`; `[echo, a, "", b]` → `a  b\n`.
- [x] AC2: `pwd` writes `state.currentDir()` + `\n`; extra args are ignored.
- [x] AC3: `exit` calls `state.requestExit()`, writes nothing, ignores its arguments.
- [x] AC4: none of the three writes to `io.err()`; `Main` dispatches to them; M2 tests pass unchanged.

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-05: `CdCommand`
- **Kind:** change
- **Type:** unit
- **Milestone:** M3
- **Risk:** high (path handling from user input and `HOME`; sets the cwd used by external commands)
- **Depends on:** M3-03
- **Files (expected):** `src/main/java/shell/command/CdCommand.java`, `src/main/java/shell/Main.java`; tests: `src/test/java/shell/command/CdCommandTest.java` (`@TempDir`)

**Acceptance criteria**
- [x] AC0: current behavior pinned by M2-04.
- [x] AC1: absolute, relative and `..` paths set `state.currentDir()` to the canonical dir (symlinks resolved, as today) and print nothing.
- [x] AC2: `~` → `HOME` from the state's env; `~/x` → `HOME` + `/x`; `~x` is a relative path.
- [x] AC3: a missing dir or a non-directory → `cd: <arg after ~ expansion>: No such file or directory` on `io.out()` (stream unchanged until M4-03), dir unchanged.
- [x] AC4: with `HOME` absent, the process-level behavior pinned by M2-04 AC8 is preserved (fixed in M4-05, not here).

**Notes / assumptions**
- The `IOException` → `<arg> failed to execute` path is kept but can't be tested reliably.
- Moving from `java.io.File` to `Path` is allowed only if the M2 pins stay green (STYLE.md: `File` stays unless the subtask changes that code; this one does).

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-06: `TypeCommand` + `Builtins` registry
- **Kind:** change
- **Type:** unit
- **Milestone:** M3
- **Risk:** normal (uses `PathResolver` read-only; output to the given streams)
- **Depends on:** M3-02, M3-04, M3-05
- **Files (expected):** `src/main/java/shell/command/TypeCommand.java`, `Builtins.java`, `src/main/java/shell/Main.java`; tests: `src/test/java/shell/command/TypeCommandTest.java`, `BuiltinsTest.java`

**Acceptance criteria**
- [x] AC0: current `type` behavior pinned by M2-03.
- [x] AC1: `Builtins.BUILTIN_NAMES` is exactly `{exit, echo, type, pwd, cd}`; `lookup(name)` returns a command for each and empty for anything else (including `""` and `ECHO`).
- [x] AC2: `type <builtin>` → `<name> is a shell builtin`; on `PATH` (from the state's env) → `<name> is <absolute path>`; otherwise `<name>: not found`; all on `io.out()` (stream unchanged until M4-03).
- [x] AC3: the names `type` reports as builtins equal `BUILTIN_NAMES` (no second list); `Main` dispatches through `Builtins`.

**Notes / assumptions**
- The no-argument crash stays (pinned by M2-03 AC6; fixed in M4-04).

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-07: `Parser` + command records
- **Kind:** new
- **Type:** unit
- **Milestone:** M3
- **Risk:** normal (pure function over words; no I/O)
- **Depends on:** M3-01
- **Files (expected):** `src/main/java/shell/parse/Parser.java`, `SimpleCommand.java`, `Pipeline.java`, `Redirection.java` (if the developer keeps the PLAN.md record shape now); tests: `src/test/java/shell/parse/ParserTest.java`
- **Description:** Kept in M3 by the human's choice (no simplification). For now it only wraps words.

**Acceptance criteria**
- [x] AC1: `Parser.parse([echo, a])` returns a `Pipeline` with one `SimpleCommand(args=[echo, a], redirections=[])`.
- [x] AC2: `parse([])` returns one `SimpleCommand` with empty args (M4-01 skips blank lines before parsing; until then the executor's crash on empty args stays as pinned).
- [x] AC3: `parse([""])` → args `[""]`.
- [x] AC4: the records are immutable: changing the input list after parsing doesn't change the command.

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-08: `Executor`
- **Kind:** change
- **Type:** integration
- **Milestone:** M3
- **Risk:** high (process I/O via `ProcessBuilder`, cwd and `PATH` from shell state, interrupt handling; decides which file is executed for a `PATH` lookup)
- **Depends on:** M3-06, M3-07
- **Files (expected):** `src/main/java/shell/exec/Executor.java`, `src/main/java/shell/Main.java`; tests: `src/test/java/shell/exec/ExecutorTest.java` (builtin dispatch, captured `Io`), `src/integrationTest/java/shell/exec/ExecutorIT.java` (real helpers), `src/integrationTest/java/shell/PathLookupIT.java` (AC0b pins, updated by AC8)

**Acceptance criteria**
- [x] AC0: current behavior pinned by M2-03, M2-05 and M2-06.
- [x] AC0b: the current `type`-vs-execution divergence is pinned at process level in `PathLookupIT` (`ShellProcess`, `@Tag("suspected-bug")`, `characterization: suspected bug`); the tests pass before the change. Each helper `tool` writes a distinct marker file. "Pin what is observed" applies to (iii)-(v); the expected values below come from the JDK source.
  - (i) empty entry: `PATH=":<d2>"`, `tool` in the shell's start dir and in `<d2>` → `type tool` prints `<d2>/tool`; `tool` runs the start-dir copy.
  - (ii) relative entry after `cd`: start dir `S`, `PATH="rel"`, `S/rel/tool` and `S/other/rel/tool` → `type tool` prints `S/rel/tool` before and after `cd other`; after `cd other`, `tool` runs `S/other/rel/tool`.
  - (iii) start failure falls through: `PATH="<d1>:<d2>"`, `<d1>/tool` has `#!/nonexistent/interp`, `<d2>/tool` works → `type tool` prints `<d1>/tool`; `tool` (expected) runs `<d2>/tool` and prints no `failed to execute`.
  - (iv) name with `/` joined to a `PATH` entry (M2-05 AC5 mechanics): `PATH="<p>"`, `<p>/bin/tool` and a decoy `<start dir>/bin/tool` → `type bin/tool` prints `<p>/bin/tool`; `bin/tool` (expected) runs the start-dir decoy.
  - (v) Linux only (`@EnabledOnOs(OS.LINUX)` + why-comment; the cleared env gives an ASCII path encoding there, not on macOS): `PATH="<T>/dé:<T>/d2"`, `tool` in both → `type tool` prints `<T>/d2/tool` (M3-02 rule: unrepresentable → no match); `tool` (expected) runs the `dé` copy.
  - These pins are updated to the AC8 behavior in this subtask (not deleted), and the change is listed in the approval summary.
- [x] AC1: a builtin name runs the `Builtins` command with the full args and the given `Io`.
- [x] AC2: an external command found on the state's `PATH` runs with the exact args in `state.currentDir()`, and `execute` returns only after it finished (the helper writes its args and `pwd` to a file; the file is complete when `execute` returns).
- [x] AC3: `PATH` comes from `ShellState`, not `System.getenv`: a state whose `PATH` holds a temp bin runs that helper.
- [x] AC4: the child's environment equals the state's environment.
- [x] AC5: not found → `<cmd>: command not found` on `io.out()`; start failure (bad interpreter) → `<cmd>: failed to execute` on `io.out()` (streams unchanged until M4-03).
- [x] AC6: if the calling thread is interrupted while waiting, `execute` returns with the interrupt flag still set.
- [x] AC7: externals keep `inheritIO`; `Main` runs commands only through `Executor`; M2-06 passes unchanged.
- [x] AC8: `type` and execution resolve the same file. For a non-builtin name, `Executor` calls `PathResolver` once, with the state's `PATH`, and starts the returned absolute path (its `toString()`, byte-identical to what `type` prints) as the program. There is no second lookup: not by name in the JDK, and not via `System.getenv("PATH")`. The AC0b pins become:
  - (i) `tool` runs `<d2>/tool`; the start-dir marker is absent (empty entries keep resolving against `/`, M3-02 AC4; an empty `PATH` entry never runs a copy from the current directory).
  - (ii) after `cd other`, `type tool` prints `S/rel/tool` and `tool` runs `S/rel/tool`; the `S/other/rel` marker is absent (relative `PATH` entries resolve against the JVM start dir `user.dir` for both `type` and exec).
  - (iii) `tool: failed to execute` on `io.out()` (stream unchanged until M4-03; no fallthrough to a later directory); the `<d2>` marker is absent; the shell continues.
  - (iv) `bin/tool` runs `<p>/bin/tool`; the start-dir decoy marker is absent (interim until M4-06 replaces the handling of names with `/`).
  - (v) `tool` runs `<T>/d2/tool`; the `dé` marker is absent.
- [x] AC9: the child's `argv[0]` (a script's `$0`) is that same absolute path string; `argv[1..]` stay exactly as typed (AC2). Test: a helper script writes `$0` to a file, and it equals the path `type` printed for the same name and the same state.

**Notes / assumptions**
- `inheritIO` output can't be captured in-process; ITs use helpers that write files.
- Today the child isn't destroyed on interrupt; that is kept (no behavior change). Flagged for the auditor.
- In production the state's env is `System.getenv()`, so AC4 changes nothing observable.
- Human decision (2026-12-01): fix the `type`-vs-execution divergence here (M3-02 audit, first advisory finding). Today `PathResolver` is only a gate. `ProcessBuilder` gets the bare name, and the JDK (`childproc.c`, `JDK_execvpe`) searches the **JVM's** `PATH`, not the child's env. That search treats empty entries as `./`, resolves relative entries against `pb.directory(currentDir)`, and moves on to the next dir after `ENOENT` (bad interpreter). AC8 therefore also makes AC3 meaningful in-process: a state `PATH` that isn't the JVM's `PATH` can only work if the resolved path is executed. The tester should confirm this reading in the red step.
- `argv[0]` (AC9, confirmed by human Q2, 2026-12-01): `ProcessBuilder` passes the program string as `argv[0]`, and the JDK can't set them separately. Today a binary sees the bare name (`tool`), and a script's `$0` is the JDK-built `<entry>/tool`. After AC8, both see the absolute path. Bash passes the name as typed as `argv[0]`. Visible effects: usage messages and `ps` show the full path; multi-call binaries that dispatch on the basename still work. Keeping the typed name would need native `posix_spawn` through FFM or an `exec -a` shell wrapper (not POSIX `sh`); both are rejected as out of proportion. M4-06 follows the same decision for names with `/`.
- The M3-02 `PathResolver` contract is unchanged (`PathResolver` gets no base-dir parameter, Q1): empty entries → `/` (so an empty `PATH` entry never runs a copy from the current directory, Q3), relative entries → the JVM start dir (`user.dir`, Q1), `PATH=""` → nothing found, unrepresentable candidate → no match. Execution now follows the same contract, so `PATH=""` gives `command not found`, and an unrepresentable-only match gives `command not found`.
- Check/use: the gap between the `isFile`/`canExecute` check and the start now covers one fixed path. A file removed in between gives `failed to execute` with no fallthrough to a later directory (Q4; today the JDK fell through to a later dir). A file replaced in between runs the replacement, as in any shell.
- The program string is converted with the JVM path encoding. `PathResolver` only returns representable paths (M3-02), so the bytes the child executes match the file that was checked.
- In-process `ExecutorIT` resolves relative `PATH` entries against the Gradle worker's cwd (the JVM start dir), so (ii) is tested only at process level, in `PathLookupIT`.
- Human spec revision approval (2026-12-01, Q1–Q5): **M3-08 spec revision approved.** Q1: relative `PATH` entries resolve against the JVM start dir (`user.dir`) for both `type` and exec (`PathResolver` gets no base-dir parameter; AC8(ii) runs `S/rel/tool`). Q2: accepted the absolute path as `argv[0]`/`$0` (AC9). Q3: confirmed an empty `PATH` entry never runs a copy from the current directory (AC8(i)). Q4: confirmed a start failure prints `<cmd>: failed to execute` with no fallthrough to a later directory (AC8(iii)). Q5: `M3-08` approved with these answers, and `M4-06` updated accordingly.

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-09: `Shell` REPL + thin `Main`
- **Kind:** change
- **Type:** unit
- **Milestone:** M3
- **Risk:** normal (reads the given input stream; no new I/O)
- **Depends on:** M3-08
- **Files (expected):** `src/main/java/shell/Shell.java`, `src/main/java/shell/Main.java`; tests: `src/test/java/shell/ShellTest.java`

**Acceptance criteria**
- [x] AC0: current loop behavior pinned by M2-02 and all M2 integration tests.
- [x] AC1: a `Shell` with input `echo a\nexit\n` writes `$ a\n$ ` to `io.out()` and returns status 0; the prompt is flushed before each read.
- [x] AC2: lines after `exit` aren't executed.
- [x] AC3: `Main` only wires `System.in/out/err`, `System.getenv()` and `user.dir` into `Shell` and turns its status into the process exit status; it has no REPL, dispatch or builtin logic.
- [x] AC4: the M1 `DefaultCharset` suppression is removed; input is read with an explicit UTF-8 charset (the JDK 25 default, so behavior is unchanged).

**Notes / assumptions**
- Crashes on empty lines and EOF still propagate (pinned; fixed in M4-01/M4-02).

**Status:** done
**Attempts (current red test):** 1/3

---

## M3-INT: M3 integration: wiring of the split classes
- **Kind:** new
- **Type:** integration
- **Milestone:** M3
- **Risk:** high (verifies process execution wiring: cwd and `PATH` from shell state)
- **Depends on:** M3-01, M3-02, M3-03, M3-04, M3-05, M3-06, M3-07, M3-08, M3-09
- **Files (expected):** `src/integrationTest/java/shell/ShellWiringIT.java` (in-process `Shell` with real components)

**Acceptance criteria**
- [x] AC1: dispatch and `type` agree: for every name in `BUILTIN_NAMES`, `type` says builtin, and a helper with the same name on `PATH` (writing a marker file) is never run.
- [x] AC2: `cd sub`, then `pwd` prints `sub`, and an external helper run next sees `sub` as its cwd.
- [x] AC3: with `PATH` from the `Shell`'s env, `type helper` reports the same path that execution uses.
- [x] AC4: `exit` ends `Shell.run` with status 0 and nothing after it runs.
- [x] AC5: every M2 integration test passes unchanged (tokenizer cases now in `TokenizerTest`), and no `TODO(M3)` suppression remains in `src/main`.

**Notes / assumptions**
- The approval summary should include a manual check of interactive programs (`vim`, `less`) through `installDist`, since `inheritIO` with a TTY can't be tested automatically.

**Status:** done
**Attempts (current red test):** 0/3

---

## M4-01: Blank lines re-prompt
- **Kind:** change
- **Type:** unit
- **Milestone:** M4
- **Risk:** normal (input handling in the loop; no I/O changes)
- **Depends on:** M3-INT
- **Files (expected):** `src/main/java/shell/Shell.java`; tests: `src/test/java/shell/ShellTest.java`, `src/integrationTest/java/shell/ReplIT.java` (update pins)

**Acceptance criteria**
- [x] AC0: current behavior pinned by M2-02 AC3/AC4 (crash).
- [x] AC1: an empty line prints nothing and the shell prompts again: `\necho a\nexit\n` → stdout `$ $ a\n$ `, stderr empty.
- [x] AC2: a line of only spaces and tabs behaves the same.
- [x] AC3: a line that tokenizes to `[""]` (`''`) is not blank: it still reaches the executor (`: command not found`).
- [x] AC4: the M2 suspected-bug pins for empty/blank lines are updated to the new behavior (not deleted), and the change is listed in the approval summary.

**Status:** done
**Attempts (current red test):** 1/3

---

## M4-02: EOF ends the shell with status 0
- **Kind:** change
- **Type:** unit
- **Milestone:** M4
- **Risk:** normal (loop termination; no I/O changes)
- **Depends on:** M4-01
- **Files (expected):** `src/main/java/shell/Shell.java`, `src/main/java/shell/Main.java`; tests: `ShellTest.java`, `ReplIT.java` (update pins)

**Acceptance criteria**
- [ ] AC0: current behavior pinned by M2-02 AC5/AC6.
- [ ] AC1 (decision 4): EOF at the prompt ends the shell with status 0 and prints nothing more: `echo hi\n` + EOF → stdout `$ hi\n$ `, stderr empty, exit code 0.
- [ ] AC2: a last line without a newline still runs: `echo hi` + EOF → `$ hi\n$ `, exit 0.
- [ ] AC3: empty stdin → stdout `$ `, exit 0.
- [ ] AC4: the M2 EOF suspected-bug pins are updated.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M4-03: Builtin and shell errors on stderr
- **Kind:** change
- **Type:** unit
- **Milestone:** M4
- **Risk:** normal (only changes the stream for existing messages)
- **Depends on:** M3-INT
- **Files (expected):** `src/main/java/shell/command/CdCommand.java`, `TypeCommand.java`, `src/main/java/shell/exec/Executor.java`; tests: `CdCommandTest`, `TypeCommandTest`, `ExecutorTest`, and updated pins in `BuiltinsIT`, `CdIT`, `PathLookupIT`, `ExternalCommandIT`, `src/e2eTest/java/shell/NavigationE2ETest.java`
- **Description:** Approved behavior change (decision 4, STYLE.md): the wording stays, only the stream changes.

**Acceptance criteria**
- [ ] AC0: the current stream (stdout) of each message is pinned by the M2 tests.
- [ ] AC1: `cd: <arg>: No such file or directory` goes to stderr; nothing goes to stdout.
- [ ] AC2: `type`'s `<name>: not found` goes to stderr.
- [ ] AC3: `<cmd>: command not found` goes to stderr.
- [ ] AC4: `<cmd>: failed to execute` goes to stderr (and `cd`'s `<arg> failed to execute` too, checked by code review because it can't be triggered).
- [ ] AC5: the text of every message is unchanged.
- [ ] AC6: normal output (`type echo`, `pwd`, `echo`) stays on stdout.
- [ ] AC7: the M2 pins and E2 (M2-E2) are updated to expect stderr; listed as an approved behavior change in the approval summary.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M4-04: `type` with no argument
- **Kind:** change
- **Type:** unit
- **Milestone:** M4
- **Risk:** normal (argument validation)
- **Depends on:** M3-INT
- **Files (expected):** `src/main/java/shell/command/TypeCommand.java`; tests: `TypeCommandTest.java`, `BuiltinsIT.java` (update pin)

**Acceptance criteria**
- [ ] AC0: current behavior pinned by M2-03 AC6.
- [ ] AC1 (decision 4): `type` with no argument prints nothing on stdout or stderr and the shell prompts again.
- [ ] AC2: the M2 suspected-bug pin is updated.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M4-05: `cd` with no argument / `HOME` unset
- **Kind:** change
- **Type:** unit
- **Milestone:** M4
- **Risk:** high (path handling from user input and `HOME`)
- **Depends on:** M4-03
- **Files (expected):** `src/main/java/shell/command/CdCommand.java`; tests: `CdCommandTest.java`, `CdIT.java` (update pins)

**Acceptance criteria**
- [ ] AC0: current behavior pinned by M2-04 AC4, AC7, AC8.
- [ ] AC1 (decision 4): `cd` with no argument changes to the canonical `HOME` and prints nothing.
- [ ] AC2: with `HOME` unset, `cd`, `cd ~` and `cd ~/x` each print `cd: HOME not set` on stderr, nothing on stdout, and the dir is unchanged (no crash).
- [ ] AC3: `cd` with `HOME` set to a missing dir → `cd: <HOME value>: No such file or directory` on stderr, dir unchanged.
- [ ] AC4: the M2 suspected-bug pins (`cd` no argument, `cd ~` NPE, `cd ~/x` → `null/x`) are updated.

**Notes / assumptions**
- `HOME` set to an empty string isn't covered by the decisions (bash makes `cd` a no-op). Not pinned (accepted at SUBTASKS approval, decision 10).

**Status:** pending
**Attempts (current red test):** 0/3

---

## M4-06: Command names containing `/`
- **Kind:** change
- **Type:** integration
- **Milestone:** M4
- **Risk:** high (a path from user input decides which file is executed; file-system checks and process start; relative names must resolve against the shell's cwd, never the JVM's cwd or `PATH`)
- **Depends on:** M3-INT, M4-03
- **Files (expected):** `src/main/java/shell/PathResolver.java`, `src/main/java/shell/command/TypeCommand.java`, `src/main/java/shell/exec/Executor.java`; tests: `src/test/java/shell/PathResolverTest.java`, `src/test/java/shell/command/TypeCommandTest.java`, `src/integrationTest/java/shell/exec/ExecutorIT.java`, `src/integrationTest/java/shell/PathLookupIT.java` (update pins)
- **Description:** Decision 9 (bash). A command name that contains `/` anywhere is never a builtin and is never looked up on `PATH`. It is resolved as a path (absolute as given, relative against `state.currentDir()`) and runs directly if it is an executable regular file.

**Acceptance criteria**
- [ ] AC0: current behavior pinned by the M2-05 AC5 suspected-bug tests (`type ./hello` → `not found`, `type /bin/sh` → `not found`, `/bin/sh -c true` → `command not found`) and by M3-08 AC0b(iv)/AC8(iv) (`bin/tool` slash-name lookup and exec in `PathLookupIT`, where `bin/tool` was joined to a `PATH` entry `<p>/bin/tool`). They are updated to the new behavior in this subtask (not deleted), and the change is listed in the approval summary.
- [ ] AC1: an absolute name of an executable regular file in a dir that is not on `PATH` runs directly: `<tmp>/tools/hello a 'b c'` → the helper receives exactly `a` and `b c` and runs in `state.currentDir()`.
- [ ] AC2: relative names resolve against `state.currentDir()`: after `cd sub`, `./hello` and `../sub/hello` run `sub/hello`, and `bin/hello` (no leading `./`) runs `<cwd>/bin/hello`. At process level: the shell starts in `A`, which holds a decoy `A/hello` (writes marker `A`), runs `cd B`, then `./hello`; only `B/hello` runs.
- [ ] AC3: `PATH` is not searched: with `PATH` = dir `p` containing `p/bin/hello` and no `bin/hello` under the cwd, `bin/hello` prints `bin/hello: No such file or directory` on stderr and the `PATH` helper doesn't run (no marker).
- [ ] AC4: a missing file → `<cmd>: No such file or directory` on stderr, nothing on stdout, and the shell prompts again.
- [ ] AC5: a regular file without execute permission → `<cmd>: Permission denied` on stderr (skipped when running as root); a directory → `<cmd>: Is a directory` on stderr. Nothing runs in either case.
- [ ] AC6: an executable that fails to start (`#!/nonexistent/interp`) keeps the existing `<cmd>: failed to execute` on stderr.
- [ ] AC7: `type` with a name containing `/`: an executable regular file → `<name> is <name>` on stdout, the name as typed (`./hello is ./hello`, `/bin/sh is /bin/sh`); a missing file, a non-executable file or a directory → `<name>: not found` on stderr. Relative names resolve against `state.currentDir()`.
- [ ] AC8: names without `/` are unchanged (builtins first, then `PATH`); every other M2/M3 PATH and `type` test passes unchanged.

**Notes / assumptions**
- Bash's `type` wording is `bash: type: <name>: not found`; the shell's existing `<name>: not found` is kept (decision 4: wording unchanged).
- `argv[0]` (decided by M3-08 AC9; human Q2/Q5 approval, 2026-12-01): pass the resolved absolute path as the program to `ProcessBuilder`, so the JDK never resolves a relative program name itself (against the JVM's cwd or the JVM's `PATH`). The child sees the resolved absolute path as `argv[0]` (`$0`), matching M3-08 AC9 (while bash passes the name as typed).
- `~/bin/x` is not expanded (`~` only works in `cd`, per Non-goals), so it is a relative path starting with a dir named `~`.
- Executable symlinks are followed (as `Files.isExecutable` / `File.canExecute` do).
- Interaction with M5 (redirection) and M6 (pipelines) needs no extra work: they go through the same `Executor` resolution.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M4-E4: E2E blank lines, missing args, EOF (E4)
- **Kind:** new
- **Type:** e2e
- **Milestone:** M4
- **Risk:** normal (tests only, expected `already green`)
- **Depends on:** M4-01, M4-02, M4-04, M4-05
- **Files (expected):** `src/e2eTest/java/shell/RobustnessE2ETest.java`

**Acceptance criteria**
- [ ] AC1 (E4): given the installed shell (`HOME` = a temp dir), when stdin is an empty line, a blank line, `cd`, `type`, then EOF (no `exit`), then there is no stack trace (stderr empty), stdout is five prompts `$ $ $ $ $ `, and the exit code is 0.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M4-E5: E2E errors on stderr (E5)
- **Kind:** new
- **Type:** e2e
- **Milestone:** M4
- **Risk:** normal (tests only, expected `already green`)
- **Depends on:** M4-03
- **Files (expected):** `src/e2eTest/java/shell/ErrorStreamE2ETest.java`

**Acceptance criteria**
- [ ] AC1 (E5): given the installed shell, when the session runs `cd /nonexistent`, `nosuch`, `type nosuch`, `exit`, then stderr is `cd: /nonexistent: No such file or directory\nnosuch: command not found\nnosuch: not found\n`, stdout is only prompts (`$ $ $ $ `), and the exit code is 0.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M4-INT: M4 integration: error streams, EOF, command paths
- **Kind:** new
- **Type:** integration
- **Milestone:** M4
- **Risk:** high (verifies that command names with `/` from input resolve against the shell's cwd in both `type` and execution; also stream routing and loop termination)
- **Depends on:** M4-01, M4-02, M4-03, M4-04, M4-05, M4-06, M4-E4, M4-E5
- **Files (expected):** `src/integrationTest/java/shell/RobustnessIT.java`

**Acceptance criteria**
- [ ] AC1: in an in-process `Shell` with real components, every error path (`cd` missing dir, `cd` with `HOME` unset, `type` not found, command not found, failed to execute, and the M4-06 paths `./missing` → `No such file or directory` and a non-executable `./file` → `Permission denied`) writes its text to `io.err()`, and `io.out()` holds only prompts.
- [ ] AC2: EOF on the input stream ends `Shell` normally; the `Main` subprocess exits 0 with empty stderr.
- [ ] AC3: blank lines never reach the executor: a session mixing blank lines and `pwd` shows only prompts and `pwd` output.
- [ ] AC4: no `suspected-bug` test still expects a crash for blank lines, EOF, `cd` or `type`, or `not found` for an existing executable named with `/`; `./gradlew test integrationTest` passes.
- [ ] AC5: for names with `/`, `type` and execution agree in one session through `Shell`: after `cd sub`, `type ./helper` prints `./helper is ./helper` and `./helper` runs `sub/helper`; `type ./missing` and `./missing` both report on `io.err()` and nothing runs.
**Status:** pending
**Attempts (current red test):** 0/3

---

## M5-01: Tokenizer emits redirection operators
- **Kind:** change
- **Type:** unit
- **Milestone:** M5
- **Risk:** high (parses user input into operators that decide which files get opened and truncated)
- **Depends on:** M4-INT
- **Files (expected):** `src/main/java/shell/parse/Tokenizer.java`, `Token.java`, `Operator.java`, `Parser.java` (accepts tokens), `src/main/java/shell/Shell.java` (call site); tests: `TokenizerTest.java`, `ParserTest.java`

**Acceptance criteria**
- [ ] AC0: every existing `TokenizerTest` case is migrated to the `Token` API as `Word` tokens with the same text. The only exceptions are the M2-01 AC7 rows with `>` (`a>f`, `2>`), which change here by approval. The `|` rows stay words until M6-01.
- [ ] AC1: unquoted `>`, `1>`, `>>`, `1>>`, `2>`, `2>>` as separate words become `Op(STDOUT)`, `Op(STDOUT)`, `Op(STDOUT_APPEND)`, `Op(STDOUT_APPEND)`, `Op(STDERR)`, `Op(STDERR_APPEND)`.
- [ ] AC2 (decision 5): glued forms split: `echo a>f` → `Word(echo) Word(a) Op(STDOUT) Word(f)`; `a>>f`; `echo a 2>f`; `>f`.
- [ ] AC3: a digit is an fd only when it starts a word: `a2>f` → `Word(a2) Op(STDOUT) Word(f)`; `x1>>f` → `Word(x1) Op(STDOUT_APPEND) Word(f)`; `"2">f` → `Word(2) Op(STDOUT) Word(f)`; `3>f` → `Word(3) Op(STDOUT) Word(f)`.
- [ ] AC4: quoted or escaped operators stay words: `'>'`, `">"`, `\>`, `'2>'`, `2\>`.
- [ ] AC5: `>>>` → `Op(STDOUT_APPEND) Op(STDOUT)`; `> >` → two `Op(STDOUT)` (the parser rejects them in M5-02).
- [ ] AC6: `Parser` accepts the token list, and word-only input gives the same `SimpleCommand` as before.
- [ ] AC7 (decision 10): an unquoted `&` right after a redirection operator, glued or as the first character of the next word, makes one fd-duplication token holding the operator and the `&` word joined, never `Op(...) Word(&…)`: `2>&1` → `FdDup("2>&1")`; `ls 2>&1` → `Word(ls) FdDup("2>&1")`; `>&2` → `FdDup(">&2")`; `1>>&2` → `FdDup("1>>&2")`; `2>&-` → `FdDup("2>&-")`; `2> &1` → `FdDup("2>&1")`; `echo a>&1` → `Word(echo) Word(a) FdDup(">&1")`.
- [ ] AC8: `&` anywhere else is an ordinary word character, as today: `echo a&b` → `Word(echo) Word(a&b)`; `&1` → `Word(&1)`. A quoted or escaped `&` after an operator is a file name (bash): `2>'&1'` and `2>\&1` → `Op(STDERR) Word(&1)`.

**Notes / assumptions**
- fds other than 1 and 2 are a non-goal, so `3>f` treats `3` as a word (bash would open fd 3). Accepted at SUBTASKS approval (decision 10).
- fd duplication stays a non-goal; it is only recognized so that M5-02 can reject it (decision 10). The token shape (`Token.FdDup(String text)` in PLAN.md) is indicative; the developer may choose another, as long as the parser can tell it apart from a word.
- `&>f` / `&>>f` (bash: redirect both streams) aren't covered by decision 10. With AC8 they tokenize as `Word(&) Op(STDOUT) Word(f)`, so the shell tries to run a command named `&` and writes its `command not found` into `f`. Not pinned here; flagged for the human.
- Between M5-01 and M5-02, how `Parser` handles `Op` tokens is left open; M5-02 follows right away.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M5-02: Parser builds redirections; syntax errors
- **Kind:** change
- **Type:** unit
- **Milestone:** M5
- **Risk:** high (turns user input into file targets)
- **Depends on:** M5-01
- **Files (expected):** `src/main/java/shell/parse/Parser.java`, `Redirection.java`, `SimpleCommand.java`, `SyntaxException.java`, `src/main/java/shell/Shell.java`; tests: `ParserTest.java`, `ShellTest.java`

**Acceptance criteria**
- [ ] AC0: the M3-07 `ParserTest` cases (migrated in M5-01) still pass.
- [ ] AC1: `echo a > f` → args `[echo, a]`, redirections `[Redirection(1, "f", false)]`; `>>` → `append = true`; `2>`/`2>>` → fd 2; `1>` is the same as `>`.
- [ ] AC2: redirections may appear anywhere and are removed from the args: `> f echo a` and `echo > f a` → args `[echo, a]`.
- [ ] AC3: several redirections keep their order: `echo a > f1 2> e > f2` → `[(1,f1), (2,e), (1,f2)]`.
- [ ] AC4: a command of only redirections is valid: `> f` → args `[]`, redirections `[(1,f)]`.
- [ ] AC5: a missing target throws `SyntaxException`: `echo a >` → `syntax error near unexpected token 'newline'`; `echo a > > f` → `syntax error near unexpected token '>'` (the operator as typed, e.g. `'2>>'`).
- [ ] AC6: `Shell` prints a syntax error on stderr, runs nothing (no file created) and prompts again.
- [ ] AC7: target text is kept verbatim (no `~` expansion): `> ~/f` → target `~/f`.
- [ ] AC8 (decision 10): any fd-duplication token throws `SyntaxException` with the message `syntax error: fd duplication (<text>) is not supported`, where `<text>` is the token text from M5-01 AC7: `ls 2>&1` → `syntax error: fd duplication (2>&1) is not supported`; `echo a 1>>&2` → `… (1>>&2) …`.
- [ ] AC9 (decision 10): `Shell` prints that message on stderr (nothing on stdout but prompts), runs nothing and creates no file: in a `@TempDir` cwd, `echo a 2>&1`, `echo a > f 2>&1` and `echo a 2> &1` leave the dir empty (no `&1`, no `f`), and the next line runs normally.

**Notes / assumptions**
- The missing-target wording uses the same bash pattern that decision 6 approved for pipes (straight quotes, `newline` at the end of the line). Accepted at SUBTASKS approval (decision 10).
- The fd-duplication message is the shell's own wording (bash supports `2>&1`, so it has no error text to copy). The `syntax error:` prefix matches the other syntax errors.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M5-03: Redirection for builtins
- **Kind:** change
- **Type:** integration
- **Milestone:** M5
- **Risk:** high (creates and truncates files from user input; resource handling)
- **Depends on:** M5-02
- **Files (expected):** `src/main/java/shell/exec/Executor.java` (plus a small helper class in `shell.exec` if needed); tests: `src/integrationTest/java/shell/exec/BuiltinRedirectionIT.java`

**Acceptance criteria**
- [ ] AC0: executor behavior without redirections is pinned by `ExecutorTest`/`ExecutorIT` (M3-08) and the M4 tests.
- [ ] AC1: `echo hi > f` creates `f` with `hi\n` (truncating an existing `f`) and writes nothing to `io.out()`.
- [ ] AC2: `>>` appends, creating the file if it's missing.
- [ ] AC3: `2>`/`2>>` capture builtin errors: `cd nosuch 2> e` → `e` holds `cd: nosuch: No such file or directory\n` and `io.err()` is empty; `echo hi 2> e` creates an empty `e` and prints `hi`.
- [ ] AC4: relative targets resolve against `state.currentDir()` (after `cd sub`); absolute targets are used as given.
- [ ] AC5 (decision 5): repeated redirections: `echo a > f1 > f2` → `f1` exists and is empty, `f2` holds `a\n`; same for fd 2.
- [ ] AC6 (decision 5): a missing parent dir → `<target>: No such file or directory` on `io.err()` and the builtin doesn't run (`cd sub > nodir/f` leaves the dir unchanged); targets before it in the list are already created.
- [ ] AC7: other open failures follow the same pattern: a directory target → `<target>: Is a directory`; an unwritable target → `<target>: Permission denied` (skipped when running as root); an empty target (`> ''`) → `: No such file or directory`, and nothing is truncated.
- [ ] AC8: `> f` alone creates or truncates `f` and runs nothing.
- [ ] AC9: files are closed after each command: the content is complete when `execute` returns, and on Linux the number of entries in `/proc/self/fd` is unchanged after 200 redirected runs (`assumeTrue` Linux).

**Notes / assumptions**
- AC7's wording is bash's, beyond decision 5; accepted at SUBTASKS approval (decision 10).
- An open failure is reported on the shell's stderr even when an earlier `2>` target was already opened (bash would write it into that target). Accepted at SUBTASKS approval (decision 10).

**Status:** pending
**Attempts (current red test):** 0/3

---

## M5-04: Redirection for external commands
- **Kind:** change
- **Type:** integration
- **Milestone:** M5
- **Risk:** high (process I/O with file redirects; resource handling)
- **Depends on:** M5-03
- **Files (expected):** `src/main/java/shell/exec/Executor.java`; tests: `src/integrationTest/java/shell/exec/ExternalRedirectionIT.java`

**Acceptance criteria**
- [ ] AC0: external execution without redirections is pinned by `ExecutorIT` (M3-08) and `ExternalCommandIT`.
- [ ] AC1: `helper > f` puts the child's stdout in `f` (truncated), `>>` appends; the child's stderr stays inherited.
- [ ] AC2: `helper 2> e` / `2>>` puts the child's stderr in `e`; stdout stays inherited.
- [ ] AC3: `helper > o 2> e` redirects both.
- [ ] AC4: relative targets resolve against `state.currentDir()`.
- [ ] AC5: repeated redirections create every target in order and the last one wins.
- [ ] AC6: an open failure prints the M5-03 message and the process isn't started (the helper's marker file doesn't exist).
- [ ] AC7: redirections are applied before the lookup, as in bash: `nosuch > f` creates `f` and prints `nosuch: command not found` on stderr; `nosuch 2> e` puts that message in `e` (same for `failed to execute`).
- [ ] AC8: without redirections, `inheritIO` is unchanged (`ExternalCommandIT` passes unchanged).
- [ ] AC9: no fd leak (Linux `/proc/self/fd` check as in M5-03) and no child left running after `execute` returns.

**Notes / assumptions**
- AC7 is bash behavior; accepted at SUBTASKS approval (decision 10).

**Status:** pending
**Attempts (current red test):** 0/3

---

## M5-E6: E2E redirection operators (E6)
- **Kind:** new
- **Type:** e2e
- **Milestone:** M5
- **Risk:** high (any failure is fixed in redirection code)
- **Depends on:** M5-03, M5-04
- **Files (expected):** `src/e2eTest/java/shell/RedirectionE2ETest.java`

**Acceptance criteria**
- [ ] AC1 (E6): given a temp dir, when the session runs `echo one > out.txt`, `echo two >> out.txt`, `cat out.txt`, `cat missing 2> err.txt`, `echo x 1> o1.txt`, `exit`, then stdout shows `one` and `two` from `cat`, `out.txt` holds `one\ntwo\n`, `err.txt` holds cat's error, `o1.txt` holds `x\n`, and nothing extra is on stderr.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M5-E7: E2E redirection after `cd` (E7)
- **Kind:** new
- **Type:** e2e
- **Milestone:** M5
- **Risk:** high (any failure is fixed in redirection path handling)
- **Depends on:** M5-03
- **Files (expected):** `src/e2eTest/java/shell/RedirectionCwdE2ETest.java`

**Acceptance criteria**
- [ ] AC1 (E7): given a subdirectory `sub`, when the session runs `cd sub`, `echo hi > f.txt`, `exit`, then `sub/f.txt` exists with `hi\n` and nothing was written in the starting dir.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M5-INT: M5 integration: redirection end to end
- **Kind:** new
- **Type:** integration
- **Milestone:** M5
- **Risk:** high (file I/O from input across tokenizer, parser and executor)
- **Depends on:** M5-01, M5-02, M5-03, M5-04, M5-E6, M5-E7
- **Files (expected):** `src/integrationTest/java/shell/RedirectionIT.java`

**Acceptance criteria**
- [ ] AC1: quoted or escaped operators stay words through the whole shell: `echo '>' x` prints `> x`, `echo a\>b` prints `a>b`, and no file is created.
- [ ] AC2: redirections are removed from the args for builtins and externals (a helper receives only its real args).
- [ ] AC3: a builtin (`echo`) and an external helper that echoes its args produce identical file content for the same redirection.
- [ ] AC4: relative targets resolve against the shell's current dir, not the JVM cwd (subprocess: start in `A`, `cd B`, `echo x > f` → `B/f` exists, `A/f` doesn't).
- [ ] AC5: files are closed between commands: `echo one > f`, then an external `cat f` in the same session prints `one`; after `echo two >> f`, `f` holds `one\ntwo\n`.
- [ ] AC6: in one session, `2>` captures a builtin error and a `command not found` error.
- [ ] AC7: after `echo a >` (syntax error on stderr), the next command still runs normally.
- [ ] AC8 (decision 10): through the whole shell (subprocess), `ls 2>&1` prints `syntax error: fd duplication (2>&1) is not supported` on stderr, `ls` doesn't run (nothing on stdout but prompts), no file named `&1` exists in the cwd afterwards, and the next command runs normally.

**Notes / assumptions**
- The approval summary should repeat the manual `vim`/`less` check (single commands without redirection keep `inheritIO`).

**Status:** pending
**Attempts (current red test):** 0/3

---

## M6-01: Tokenizer emits `|`
- **Kind:** change
- **Type:** unit
- **Milestone:** M6
- **Risk:** high (parses user input into pipeline structure)
- **Depends on:** M5-INT
- **Files (expected):** `src/main/java/shell/parse/Tokenizer.java`, `Operator.java`; tests: `TokenizerTest.java`

**Acceptance criteria**
- [ ] AC0: the existing `TokenizerTest` rows where `|` is a word (`a | b`, `a|b`) are pinned; they change here by approval.
- [ ] AC1: unquoted `|` becomes `Op(PIPE)`, separate or glued: `a|b`, `a |b`, `a| b`.
- [ ] AC2: quoted or escaped `'|'`, `"|"`, `\|` stay words.
- [ ] AC3: `||` → two `Op(PIPE)` (`||` as OR is a non-goal; the parser rejects it in M6-02).
- [ ] AC4: mixed with redirections: `ls 2>e|wc` → `Word(ls) Op(STDERR) Word(e) Op(PIPE) Word(wc)`.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M6-02: Parser builds pipelines; empty-segment errors
- **Kind:** change
- **Type:** unit
- **Milestone:** M6
- **Risk:** high (turns user input into a process graph)
- **Depends on:** M6-01
- **Files (expected):** `src/main/java/shell/parse/Parser.java`, `Pipeline.java`, `src/main/java/shell/Shell.java`; tests: `ParserTest.java`, `ShellTest.java`

**Acceptance criteria**
- [ ] AC0: the M5 `ParserTest` cases still pass (a single command is a `Pipeline` of size 1).
- [ ] AC1: `a | b | c` → a `Pipeline` of 3 `SimpleCommand`s, in order.
- [ ] AC2 (decision 6): each segment keeps its own redirections: `ls 2> e | wc -l > o` → segment 1 `[(2,e)]`, segment 2 `[(1,o)]`.
- [ ] AC3 (decision 6): empty segments throw `SyntaxException` with `syntax error near unexpected token '|'`: `| wc`, `ls |`, `ls | | wc`, `ls || wc`, `|`.
- [ ] AC4: a missing redirect target before a pipe (`ls > | wc`) → `syntax error near unexpected token '|'`.
- [ ] AC5: a segment of only redirections isn't empty: `ls | > f` → segment 2 has args `[]` and `[(1,f)]`.
- [ ] AC6: `Shell` prints the error on stderr and runs no segment (a helper's marker file isn't written).

**Status:** pending
**Attempts (current red test):** 0/3

---

## M6-03: External-only pipelines
- **Kind:** change
- **Type:** integration
- **Milestone:** M6
- **Risk:** high (process lifecycles, OS pipes, waiting and cleanup)
- **Depends on:** M6-02
- **Files (expected):** `src/main/java/shell/exec/Executor.java` (or a new `shell/exec/PipelineRunner.java`); tests: `src/integrationTest/java/shell/exec/ExternalPipelineIT.java`

**Acceptance criteria**
- [ ] AC0: single-command execution is pinned by `ExecutorIT` and `ExternalRedirectionIT` (unchanged).
- [ ] AC1: stdout of each segment reaches stdin of the next: `printf 'b\na\n' | sort | head -n 1 > out` → `out` holds `a\n`.
- [ ] AC2: `execute` returns only after every process exited (each helper writes a marker as it exits; all markers exist when `execute` returns).
- [ ] AC3: an early-exiting consumer ends the producer: `yes | head -n 1 > out` returns within the timeout with `out` = `y\n`.
- [ ] AC4 (decision 6): a segment's own redirection overrides the pipe for that stream: `helper > f | wc -c > out` → `f` holds the helper output, `out` holds `0` (trimmed); `helper 2> e | cat > out` → stderr in `e`, stdout through the pipe.
- [ ] AC5: when not redirected, the first segment's stdin, the last segment's stdout and every segment's stderr are the shell's own (checked at process level with the subprocess harness).
- [ ] AC6: a segment whose command isn't found prints `<cmd>: command not found` on stderr; the other segments still run, with empty input or output in place of that segment.
- [ ] AC7: if a segment fails to start (`failed to execute`), the message goes to stderr and no process from that pipeline is left running when `execute` returns (`ProcessHandle.current().children()` is empty).
- [ ] AC8: if the waiting thread is interrupted, the pipeline's processes are destroyed and `execute` returns with the interrupt flag set.

**Notes / assumptions**
- `ProcessBuilder.startPipeline` throws `IllegalArgumentException` when a builder in the middle doesn't use `Redirect.PIPE`. A segment with its own stdout redirection (AC4) has to split the pipeline at that point, and the next segment gets empty stdin.
- AC6 is bash behavior (not covered by decision 6); accepted at SUBTASKS approval (decision 10).
- AC8 follows PLAN.md's "on failure the started ones are destroyed"; it differs from M3's single-command behavior, which leaves the child running. Accepted at SUBTASKS approval (decision 10).

**Status:** pending
**Attempts (current red test):** 0/3

---

## M6-04: Builtins in any pipeline position
- **Kind:** change
- **Type:** integration
- **Milestone:** M6
- **Risk:** high (virtual-thread pump, concurrent stream access, deadlock and leak risks)
- **Depends on:** M6-03
- **Files (expected):** `src/main/java/shell/exec/Executor.java` (plus a pump helper in `shell.exec` if needed); tests: `src/integrationTest/java/shell/exec/BuiltinPipelineIT.java`

**Acceptance criteria**
- [ ] AC0: external pipelines are pinned by `ExternalPipelineIT` (M6-03), and builtins by their unit tests.
- [ ] AC1 (decision 6): builtin first: `echo a b c | wc -w > out` → `out` trimmed is `3`.
- [ ] AC2: builtin last: `helper | type echo` → `io.out()` gets `echo is a shell builtin\n`; the helper ran to completion (marker) and its output appears nowhere.
- [ ] AC3: builtin in the middle: `helper | echo x | cat > out` → `out` holds `x\n`.
- [ ] AC4: builtin into builtin: `echo a | echo b` → `io.out()` holds only `b\n`.
- [ ] AC5: no deadlock on large output: `echo <1 MiB argument> | true` and `echo <1 MiB argument> | head -c 1 > out` return within the timeout; a broken pipe in the pump is silent (nothing on stderr, no exception).
- [ ] AC6: an endless producer before a builtin ends: `yes | echo x` prints `x` and returns within the timeout.
- [ ] AC7: a builtin segment's own redirection overrides the pipe: `echo x > f | cat > out` → `f` holds `x\n` and `out` is empty. Builtin errors in a pipeline go to the shell's stderr or the segment's `2>` target: `cd nosuch | cat` → the `cd:` message on `io.err()`.
- [ ] AC8: when `execute` returns, every pump thread has finished (checked through the thread factory or by the downstream process having seen EOF).

**Notes / assumptions**
- AC6 (decision 8, approved 2026-11-29): a process that pipes into a builtin gets a pipe (`Redirect.PIPE`) for its stdout, and the shell closes the read end when the builtin finishes, so the producer gets SIGPIPE / EOF as in bash. This replaces the earlier `Redirect.DISCARD` idea (PLAN.md Architecture note updated), which would hang on `yes | echo x`. The producer's output is shown nowhere (AC2).
- Tests capture external output by redirecting the last segment to a file.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M6-05: `cd`/`exit` in a pipeline don't affect the shell
- **Kind:** change
- **Type:** integration
- **Milestone:** M6
- **Risk:** high (shared mutable `ShellState` across pipeline threads)
- **Depends on:** M6-04
- **Files (expected):** `src/main/java/shell/exec/Executor.java`, `src/main/java/shell/ShellState.java` (copy); tests: `src/integrationTest/java/shell/exec/PipelineStateIT.java`, `src/test/java/shell/ShellStateTest.java`

**Acceptance criteria**
- [ ] AC0: standalone `cd`/`exit` behavior is pinned by `CdCommandTest`, `ExitCommandTest` and `ShellTest`.
- [ ] AC1 (decision 6): `cd sub | cat` and `echo a | cd sub` leave `state.currentDir()` unchanged; a following `pwd` prints the old dir.
- [ ] AC2: `exit | cat` and `echo a | exit` don't end the shell; the next command runs.
- [ ] AC3: builtins in a pipeline see the shell's current dir and env as they were when the pipeline started (`pwd | cat > out` → `out` holds the current dir).
- [ ] AC4: standalone `cd` and `exit` (a pipeline of size 1) still change the shell state.
- [ ] AC5: a copy of `ShellState` is independent: changing the copy's dir or exit flag doesn't change the original.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M6-E8: E2E pipelines with builtins (E8)
- **Kind:** new
- **Type:** e2e
- **Milestone:** M6
- **Risk:** high (any failure is fixed in pipeline/concurrency code)
- **Depends on:** M6-04
- **Files (expected):** `src/e2eTest/java/shell/PipelineE2ETest.java`

**Acceptance criteria**
- [ ] AC1 (E8): given the installed shell, when the session runs `echo a b c | wc -w`, `printf 'b\na\n' | sort | head -n 1`, `ls | type echo`, `exit`, then stdout shows `3` (trimmed), `a` and `echo is a shell builtin`, and the exit code is 0.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M6-E9: E2E pipeline with redirection (E9)
- **Kind:** new
- **Type:** e2e
- **Milestone:** M6
- **Risk:** high (any failure is fixed in pipeline/redirection code)
- **Depends on:** M6-03
- **Files (expected):** `src/e2eTest/java/shell/PipelineRedirectionE2ETest.java`

**Acceptance criteria**
- [ ] AC1 (E9): given a file `in.txt` with `b\na\n`, when the session runs `cat in.txt | sort > out.txt`, `exit`, then `out.txt` holds `a\nb\n` and stdout holds only prompts.

**Status:** pending
**Attempts (current red test):** 0/3

---

## M6-INT: M6 integration: pipelines end to end
- **Kind:** new
- **Type:** integration
- **Milestone:** M6
- **Risk:** high (process lifecycles and concurrency across the whole shell)
- **Depends on:** M6-01, M6-02, M6-03, M6-04, M6-05, M6-E8, M6-E9
- **Files (expected):** `src/integrationTest/java/shell/PipelineIT.java`

**Acceptance criteria**
- [ ] AC1: data flows through a 4-segment mixed pipeline: `echo c b a | tr ' ' '\n' | sort | head -n 1 > out` → `out` holds `a\n`.
- [ ] AC2: builtin output into a slow reader is pumped completely without deadlock (`echo <1 MiB> | slowcat > out` → `out` is complete).
- [ ] AC3: process → builtin: the producer's output isn't shown and the producer has finished.
- [ ] AC4: a segment's own redirection overrides the pipe for that stream, in a session through `Shell`.
- [ ] AC5: the shell prompts again only after every segment finished (subprocess: `slowwriter | cat`, where `slowwriter` sleeps and then writes a marker; then `cat marker` on the next line shows its content).
- [ ] AC6: after a session of 50 pipelines, the shell process has no child processes left (`ProcessHandle.of(pid).descendants()` is empty), and on Linux its `/proc/<pid>/fd` count doesn't grow.

**Status:** pending
**Attempts (current red test):** 0/3

---

## Approved: 2026-11-29

## Changelog
- 2026-11-29: initial subtasks from the approved PLAN.md (planner)
- 2026-11-29: SUBTASKS approval decisions applied (planner): M6-04 AC6 approved, pipe closed after the builtin replaces `Redirect.DISCARD` (decision 8); new M4-06 "Command names containing `/`" (change, integration, Risk: high, depends on M3-INT and M4-03), M2-05 AC5 now points at it, M4-INT depends on it and gains AC5 plus extended AC1/AC4 and Risk: high (decision 9); fd duplication is rejected: M5-01 AC7-AC8, M5-02 AC8-AC9, M5-INT AC8; the other bash-style assumptions are marked accepted in their notes (decision 10); status `pending` confirmed (decision 11); marked approved
- 2026-12-01: M3-08 revised (planner, human decision 2026-12-01: fix the `type`-vs-execution divergence). Added AC0b (process-level pins of the divergence, updated in this subtask), AC8 (execute the absolute path `PathResolver` returns; one lookup), AC9 (`argv[0]`/`$0` = that path); risk reason and files extended; notes on the JDK's parent-`PATH` search, `argv[0]`, check/use, and open Q1 (relative entries after `cd`). AC0-AC7 unchanged. Pending human re-approval.
- 2026-12-23: M3-08 and M4-06 revised (planner, Mode C: recorded human Q1–Q5 answers approved 2026-12-01). M3-08: Q1 resolved (relative `PATH` entries resolve against the JVM start dir `user.dir` for both `type` and exec; `PathResolver` gets no base-dir parameter; AC8(ii) runs `S/rel/tool`), Q2–Q4 confirmed (AC9 `argv[0]`/`$0` = absolute path; AC8(i) empty `PATH` entry never runs a cwd copy; AC8(iii) start failure prints `<cmd>: failed to execute` with no fallthrough), and M3-08 spec revision marked approved (Q5). M4-06: added M3-08 AC0b(iv)/AC8(iv) (`bin/tool` slash-name exec) to AC0 pins to update, and marked its `argv[0]` note decided by M3-08 AC9 (Q5).
