# Project: Java-shell

**Mode:** adopted
**Stack profile:** java-gradle (`.agents/plugins/tdd-workflow/reference/stack-java-gradle.md`), with these deviations: **no database**, and **Gradle is not set up yet** (introducing it is the first subtask).
**Parts:** a single CLI application. At adoption it was one file, `src/Main.java` (`package src;`), with no build system.

## Purpose
A small interactive POSIX-style shell written in plain Java. It reads a line, tokenizes it with shell quoting rules, runs builtins (`exit`, `echo`, `type`, `pwd`, `cd`) or external programs found on `PATH`, and repeats. It's a learning project, and the goal is to grow it into a cleanly structured, well-tested shell.

## Users / use cases
- The author uses it interactively in a terminal to run builtins and external commands.
- Scripted use: commands piped on stdin (this is how the E2E tests drive it).

## Core features
Existing:
- REPL with a `$ ` prompt
- Tokenizer: whitespace splitting, single quotes, double quotes (backslash escapes for `" \ $ \``), backslash escapes outside quotes
- Builtins: `exit`, `echo`, `type` (builtin, PATH lookup, or not found), `pwd`, `cd` (absolute, relative, `~`, `~/…`, canonicalized)
- External commands: PATH lookup, run with `ProcessBuilder` in the shell's current directory, with inherited I/O

Remaining work, approved in discovery:
- Move to a Gradle build (wrapper, Kotlin DSL, `application` plugin, Java 25 toolchain) and to package `shell` under `src/main/java/shell/`
- Backfill characterization tests for the existing behavior
- Split `Main` into separate classes behind a command interface (your TODO)
- Robustness: no crash on empty or blank input, `cd`/`type` with no argument, or EOF (Ctrl-D)
- Output redirection: `>`, `1>`, `>>`, `1>>`, `2>`, `2>>`
- Pipelines: `cmd1 | cmd2 | …`, including builtins in a pipeline

## Non-goals
- Windows support (no PATHEXT, drive letters, or Windows quoting)
- Command history and tab completion (both need raw terminal mode)
- A database or persistence of any kind
- Full POSIX `sh` compliance (no variables/expansion, globbing, job control, scripting constructs) unless added later through the planner

## Stack
| Area | Choice | Version | Reason |
|---|---|---|---|
| Language | Java | 25 (toolchain) | Current LTS, matches the installed JDK (OpenJDK 25.0.5) |
| Build system | Gradle wrapper, Kotlin DSL | 9.8.0 (matches the installed Gradle) | Stack profile. Wrapper generation is an install request |
| Architecture style | Single-module CLI, `application` plugin, main class `shell.Main` | n/a | One executable, no library consumers |
| Database | none | n/a | Not needed (human decision) |
| DB access library | none | n/a | n/a |
| Migration tool | none | n/a | n/a |
| Frameworks / libraries | JDK only | n/a | Ponytail: the JDK covers everything (ProcessBuilder, java.nio.file) |
| Lint / static analysis | Error Prone (`net.ltgt.errorprone`), Checkstyle, `javac -Xlint:all -Werror` | latest stable at install request | Human choice: catches real bugs with little noise |
| Formatter / style guide | Spotless + palantir-java-format | latest stable at install request | 4-space indent, 120 columns, close to the existing code |
| Doc tool | Javadoc (`./gradlew javadoc`, `-Xdoclint:all`) | JDK | Stack profile |

## Test levels
| Level | Enabled | Framework | Folder | Command | Runs |
|---|---|---|---|---|---|
| Unit | yes | JUnit 5 + AssertJ | `src/test/java/` | `./gradlew test` | per change |
| Integration | yes | JUnit 5 + AssertJ (`@TempDir`, real processes and files) | `src/integrationTest/java/` | `./gradlew integrationTest` | per change |
| E2E | yes | JUnit 5 + AssertJ; `installDist`, then drive `build/install/java-shell/bin/java-shell` with `ProcessBuilder` (stdin in, stdout/stderr/exit code checked) | `src/e2eTest/java/` | `./gradlew e2eTest` | end of every subtask (regression) + milestone gate + wrap-up |

Suites are defined with the `jvm-test-suite` plugin, and `check` depends on all three.

**Before the Gradle subtask is done** there is no test infrastructure. The baseline is "compiles with `javac`, 0 tests".

## Environments / profiles
- Required env vars: `PATH` (command lookup), `HOME` (`~` expansion in `cd`)
- No external services

## Constraints
- Platforms: Linux and macOS (POSIX: executable bit, `:` PATH separator)
- Performance: none beyond interactive responsiveness
- Security: the shell runs arbitrary user commands by design. Watch path handling (`cd`, redirection targets), process I/O and resource cleanup (streams/processes closed, no leaked file handles). Redirection and pipelines are `Risk: high` (file I/O from input, process/thread concurrency)

## Approved dependencies & tools
Anything not listed here needs an install request and human approval.
| Name | Version | Type (dep / dev tool) | Install command | Approved |
|---|---|---|---|---|
| JDK (OpenJDK) | 25.0.5 | dev tool | already installed | yes (pre-existing) |
| Gradle (system, SDKMAN) | 9.8.0 | dev tool | already installed; used only to generate the wrapper | yes (pre-existing) |
| Gradle wrapper | 9.8.0 | dev tool | `gradle wrapper --gradle-version 9.8.0` | yes (2026-11-29, M1-01) |
| JUnit Jupiter (junit-bom, junit-jupiter, junit-platform-launcher) | 5.14.5 | dep (test) | version catalog; resolved from Maven Central | yes (2026-11-29, M1-01) |
| AssertJ (assertj-core) | 3.27.7 | dep (test) | version catalog; resolved from Maven Central | yes (2026-11-29, M1-01) |
| ShellCheck | 0.11.0 (dnf) | dev tool | `sudo dnf install ShellCheck` (run by the human) | yes (2026-11-29, M1-01) |
| Spotless Gradle plugin (`com.diffplug.spotless`) | 8.12.0 | dev tool | version catalog `[plugins]`; resolved from Gradle Plugin Portal | yes (2026-11-30, M1-03) |
| palantir-java-format | 2.103.0 | dev tool | version catalog `[versions]`, used by Spotless; resolved from Maven Central | yes (2026-11-30, M1-03) |
| Error Prone Gradle plugin (`net.ltgt.errorprone`) | 5.2.0 | dev tool | version catalog `[plugins]`; resolved from Gradle Plugin Portal | yes (2026-11-30, M1-04) |
| Error Prone core (`com.google.errorprone:error_prone_core`) | 2.53.0 | dev tool | version catalog `[libraries]`, `errorprone` configuration; resolved from Maven Central | yes (2026-11-30, M1-04) |
| Checkstyle (`com.puppycrawl.tools:checkstyle`) | 14.5.0 | dev tool | version catalog `[versions]`, core Gradle `checkstyle` plugin `toolVersion`; resolved from Maven Central | yes (2026-12-01, M1-05) |

## Style
See `.agents/STYLE.md`.

## Commands
Valid once the Gradle subtask is done (agents should prefer `.agents/plugins/tdd-workflow/scripts/gw.sh <tasks>` over raw `./gradlew <tasks>` so builds and tests run cleanly in read-only `~/.gradle` sandboxes without retries or prompts):
- Build: `.agents/plugins/tdd-workflow/scripts/gw.sh assemble` (or `./gradlew assemble`)
- Build, no tests (developer): `.agents/plugins/tdd-workflow/scripts/gw.sh assemble testClasses integrationTestClasses e2eTestClasses`
- Refactor pre-flight, no tests (developer): `.agents/plugins/tdd-workflow/scripts/gw.sh spotlessApply checkstyleMain compileJava testClasses integrationTestClasses e2eTestClasses javadoc`
- Smoke run (developer): `.agents/plugins/tdd-workflow/scripts/gw.sh installDist && printf 'echo hi\nexit\n' | build/install/java-shell/bin/java-shell`
- Test (unit-isolated intermediate green verify): `.agents/plugins/tdd-workflow/scripts/gw.sh test`
- Test (per-change levels — post-refactor & wired changes): `.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest`
- Test (end-of-subtask regression — all levels, Gradle input cache active): `.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest`
- Test (milestone gate & wrap-up — all levels, cache bypassed): `.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest --rerun-tasks`
- Lint (analyzer): `.agents/plugins/tdd-workflow/scripts/gw.sh spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava` (plus `javadoc` when public `src/main` API changed)
- Docs: `.agents/plugins/tdd-workflow/scripts/gw.sh javadoc`

Before Gradle exists (baseline only):
- Build: `javac -Xlint:all -d <scratch>/out src/Main.java`

## Approved: 2026-11-29
