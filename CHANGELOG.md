# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## Unreleased

### Added
- Gradle build (wrapper 9.8.0, Kotlin DSL, `application` plugin, Java 25 toolchain). Main class `shell.Main`,
  start script `build/install/java-shell/bin/java-shell` from `./gradlew installDist`.
- Unit test suite (`./gradlew test`) with JUnit 5 and AssertJ.
- `integrationTest` suite (`./gradlew integrationTest`, `src/integrationTest/java`). Receives the main runtime classpath
  in system property `shell.classpath`.
- `e2eTest` suite (`./gradlew e2eTest`, `src/e2eTest/java`). Runs `installDist` first and receives the install directory
  in system property `shell.installDir`.
- `./gradlew check` runs the unit, integration and E2E suites.
- `src/test/smoke/baseline-smoke.sh`: behavior pin for the start script (stdout, stderr class, exit code) for the main
  session and the four error cases.
- `README.md` with build, run, and test instructions, and `CHANGELOG.md`.
- Spotless 8.12.0 with palantir-java-format 2.103.0 (version catalog). `./gradlew spotlessCheck` (part of `check`)
  checks the Java sources of all four source sets; `./gradlew spotlessApply` formats them.
- Error Prone 2.53.0 (Gradle plugin `net.ltgt.errorprone` 5.2.0) on every Java compile task.
- javac `-Xlint:all -Werror` on every Java compile task: lint warnings fail the build.
- Checkstyle 14.5.0 (Gradle `checkstyle` plugin, `maxWarnings = 0`) on all four source sets (`checkstyleMain`,
  `checkstyleTest`, `checkstyleIntegrationTest`, `checkstyleE2eTest`), part of `./gradlew check`. Rules in
  `config/checkstyle/checkstyle.xml`: one top-level type per file, no star imports, braces required, one variable per
  declaration, and naming. Test method names may use underscores (`method_condition_result`); production methods must
  be camelCase.
- E2E smoke test through the start script (`src/e2eTest/java/shell/SmokeE2ETest.java`): `echo hi` then `exit` gives
  stdout `$ hi\n$ `, empty stderr and exit code 0.
- `shell.support.InstalledShell` (E2E test helper): runs `${shell.installDir}/bin/java-shell` with a cleared
  environment (`JAVA_HOME`, `PATH`, `HOME` only), writes stdin then closes it, and fails with `AssertionError` (after
  killing the process, with a bounded wait) if the shell does not exit within the timeout. Large stdin cannot block
  the caller.

- Characterization tests for `shell.Main.tokenize` (`src/test/java/shell/MainTokenizeTest.java`, 7 parameterized
  methods, 30 cases). They pin the current behavior, including the accepted-silently cases (unterminated quotes,
  operator characters as ordinary words). No production code change.
- Subprocess test harness `shell.support.ShellProcess` (`src/integrationTest/java/shell/support/ShellProcess.java`). It
  runs `shell.Main` in a child JVM with a cleared environment, a working directory, stdin written and closed, and a
  hard timeout (the process tree is killed on timeout).
- Characterization tests for the harness itself (`src/integrationTest/java/shell/HarnessIT.java`, 3 tests). They pin
  that the child sees exactly the `PATH`, `HOME` and working directory the test set (an absent `HOME` is empty),
  and that 1 MiB on each of stdout and stderr is captured separately and completely without a hang. No production
  code change.
- Characterization tests for the REPL loop (`src/integrationTest/java/shell/ReplIT.java`, 11 tests). They pin prompts,
  `exit` handling, and the harness itself. Four tests tagged `suspected-bug` pin the current crashes on an empty or
  whitespace-only line and on EOF (exit code 1). No production code change.
- Characterization tests for the `echo`, `type` and `pwd` builtins (`src/integrationTest/java/shell/BuiltinsIT.java`, 11
  tests). They pin quoting and whitespace handling in `echo`, builtin and PATH lookup in `type` (stdout, empty stderr),
  and `pwd` ignoring its argument. One test tagged `suspected-bug` pins the `type` with no argument crash
  (`IndexOutOfBoundsException`, exit code 1). No production code change.
- Characterization tests for the `cd` builtin (`src/integrationTest/java/shell/CdIT.java`, 15 tests). They pin absolute,
  relative, `.`/`..`, and symlink targets (`pwd` shows the real path), `~` and `~/…` expansion, the error message for a
  missing directory or a regular file (stdout, dir unchanged), and extra arguments (only the first counts). Three tests
  tagged `suspected-bug` pin `cd` with no argument (`IndexOutOfBoundsException`), `cd ~` with `HOME` unset
  (`NullPointerException`), and `cd ~/x` with `HOME` unset (the literal path `null/x`). No production code change.
- Characterization tests for PATH lookup (`src/integrationTest/java/shell/PathLookupIT.java`, 13 tests). They pin the
  first match across `PATH` directories for `type` and execution, skipping of non-executable files and directories,
  `not found` with `PATH` unset or empty, and empty `PATH` entries not searching the working directory. Three tests
  tagged `suspected-bug` pin slash names (`./hello`, `/bin/sh`) being joined to each `PATH` directory. Running a slash
  name that resolves to the real `/bin/sh` is not pinned, because its output is non-deterministic (shared stdin). No
  production code change.
- Characterization tests for running external commands (`src/integrationTest/java/shell/ExternalCommandIT.java`, 7
  tests). They pin quoted arguments as single arguments, the working directory after `cd`, child stdout and stderr
  passed through between prompts, inherited environment, ignored non-zero exit codes, `not found` for unknown commands,
  and `failed to execute` for a bad interpreter (the shell continues in both error cases). The child's stdin is not
  pinned (shared with the shell's read-ahead buffer). No production code change.
- Characterization E2E test for a navigation and lookup session (`src/e2eTest/java/shell/NavigationE2ETest.java`, 1
  test). It runs `pwd`, `cd sub`, `pwd`, `cd ..`, `type echo`, `type nosuch`, an unknown command and `exit` through the
  installed start script, and pins the canonical directories, the builtin and not-found lookups (on stdout), and exit
  code 0. Stderr is not asserted. No production code change.
- Characterization E2E test for an external command with arguments after `cd`
  (`src/e2eTest/java/shell/ExternalCommandE2ETest.java`, 1 test). It runs `cd sub`, `hello 'a b' c`, `type hello` and
  `exit` through the installed start script, with a `hello` helper on a temporary `PATH`. It pins quoted arguments as
  single arguments, the child's real working directory (the canonical `sub` path), and `type` printing the absolute
  path. The child's `$PWD` is not asserted. No production code change.

### Changed
- Source moved from `src/Main.java` (`package src`) to `src/main/java/shell/Main.java` (`package shell`). No other
  change to the code.
- Tokenizer extracted from `shell.Main` into `shell.parse.Tokenizer.tokenize(String)`, with Javadoc and a
  `shell.parse` `package-info.java`. `Main` calls the new class; the `Main.tokenize` delegate is removed. Behavior is
  unchanged.
- The tokenizer characterization tests moved from `MainTokenizeTest` and `MainTokenizeSmokeTest` to
  `src/test/java/shell/parse/TokenizerTest.java`, which now targets `Tokenizer.tokenize`. The expected values are
  unchanged.
- One-time reformat with `spotlessApply`: `src/main/java/shell/Main.java` and
  `src/integrationTest/java/shell/MainProcessIT.java` now use the palantir layout. Layout only; no token changes.
- Error Prone and `-Xlint:all -Werror` findings in existing code are suppressed, not fixed: `@SuppressWarnings` with a
  `TODO(M3)` comment on `Main.main` (`DefaultCharset`) and `Main.findPath` (`StringSplitter`), and on the stderr drain
  in `MainProcessIT` (`UnusedVariable`). No behavior change.
- Checkstyle findings in `Main.tokenize` (`NeedBraces`, `MultipleVariableDeclarations`) are suppressed with
  `@SuppressWarnings("checkstyle:...")` and a `TODO(M3)` comment. No behavior change.
- PATH lookup extracted from `shell.Main` into `shell.PathResolver` (`new PathResolver(pathValue).find(command)` returns
  `Optional<Path>`). The `Main.findPath` wrapper and its `StringSplitter` suppression are removed. Output is unchanged
  except for two approved behavior changes (human decision, 2026-12-01):
  - A `PATH` value of `""` finds nothing. It used to search `/`.
  - A candidate whose path the path encoding cannot represent is skipped, and the search continues. It used to match
    a `?`-substituted file with a different name.
  Pinned by `PathLookupIT` and `PathResolverTest`. Javadoc documents the lookup contract.
- External command execution (`shell.exec.Executor`, wired into `shell.Main`) now resolves non-builtin commands once
  through `PathResolver` using `ShellState`'s `PATH` and starts the resolved absolute path directly instead of letting
  `ProcessBuilder` search `PATH` a second time. Execution now matches `type` for empty `PATH` entries, relative `PATH`
  entries after `cd`, bad-interpreter scripts (fails with `<cmd>: failed to execute` without falling through to later
  `PATH` entries), and unrepresentable `PATH` entries; child `argv[0]` (`$0`) is the resolved absolute path. Pinned by
  `ExecutorTest`, `ExecutorIT`, and `PathLookupIT`.

### Fixed
- Empty and whitespace-only input lines in the REPL (`shell.Shell`) now re-prompt cleanly without output instead of
  crashing with `IndexOutOfBoundsException` (exit code 1). Quoted empty words such as `''` still dispatch to the
  executor.

### Known issues
- `cd` with no argument and `type` with no argument throw an uncaught `IndexOutOfBoundsException` (exit code 1). EOF
  without `exit` throws an uncaught `NoSuchElementException` (exit code 1). Scheduled for fixing in M4.
- `cd ~` with `HOME` unset throws an uncaught `NullPointerException` (exit code 1), and `cd ~/x` with `HOME` unset
  reports the path `null/x`. Pinned by `CdIT`; scheduled for fixing in M4-05.
- Command names containing `/` are joined to each `PATH` directory: `./hello` and `/bin/sh` report `not found` unless
  `<PATH dir>/<name>` exists. Pinned by `PathLookupIT` (tag `suspected-bug`); scheduled for fixing in M4-06.
