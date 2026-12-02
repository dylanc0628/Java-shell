# Java-shell

A small interactive POSIX-style shell written in plain Java. It prints a `$ ` prompt, reads a line, tokenizes it with
shell quoting rules, runs a builtin (`exit`, `echo`, `type`, `pwd`, `cd`) or an external program found on `PATH`, and
repeats. It is a learning project. Linux and macOS are supported; Windows is not.

## Requirements

- JDK 25 (the Gradle toolchain requests Java 25; Gradle must be able to find it)
- No other tools. The Gradle wrapper (`./gradlew`) downloads Gradle 9.8.0.

## Build and install

```sh
./gradlew assemble        # compile and jar
./gradlew installDist     # create build/install/java-shell/ with bin/java-shell
```

`installDist` writes the start script to `build/install/java-shell/bin/java-shell`. The script needs `JAVA_HOME` or
`java` on `PATH`.

## Run

Interactive:

```sh
build/install/java-shell/bin/java-shell
```

Scripted (commands on stdin, one per line):

```sh
printf 'echo hi\nexit\n' | build/install/java-shell/bin/java-shell
# stdout: "$ hi" then "$ "
```

`./gradlew run` starts the shell from the build directory. It is meant for an interactive terminal. Piping input into
it does not work (Gradle does not forward stdin to the `run` task, and the shell fails with
`NoSuchElementException: No line found`), so use the installed start script for scripted runs.

## Test

Three suites, all JUnit 5 + AssertJ:

| Command | Suite | Source folder | What it runs |
|---|---|---|---|
| `./gradlew test` | unit | `src/test/java/` | Classes in isolation |
| `./gradlew integrationTest` | integration | `src/integrationTest/java/` | Code with real processes; can reference `shell.Main` |
| `./gradlew e2eTest` | E2E | `src/e2eTest/java/` | Runs `installDist` first, then the installed start script |
| `./gradlew check` | all three, plus lint | | Runs `test`, `integrationTest`, `e2eTest`, `spotlessCheck` and the four Checkstyle tasks |

To run every level from a clean state (the milestone gate and wrap-up command):

```sh
./gradlew test integrationTest e2eTest --rerun-tasks
```

Use `--rerun-tasks` (or the `clean*` tasks, e.g. `./gradlew cleanTest cleanIntegrationTest cleanE2eTest`). Do not use
`--rerun` for several suites: it applies only to the last task named, so the earlier suites can report `UP-TO-DATE`.

The suites are isolated. Each suite's Gradle task runs only its own source set's test classes, so each report lists
only that suite's classes. `e2eTest` depends on `installDist`, so it always runs against a fresh install. The lint and
compile tasks (`spotlessCheck`, `checkstyle*`, `compile*`) do not run any tests.

Gradle passes two system properties to the test JVMs:

- `shell.classpath` (integration suite): the main runtime classpath. A test can start
  `<java.home>/bin/java -cp ${shell.classpath} shell.Main` as a real process.
- `shell.installDir` (E2E suite): `build/install/java-shell`, which contains `bin/java-shell`.

### E2E tests and the launcher helper

`./gradlew e2eTest` runs `installDist` first, so the tests always exercise the current start script. To run one
test class:

```sh
./gradlew e2eTest --tests 'shell.SmokeE2ETest'
```

E2E tests drive the installed start script through `shell.support.InstalledShell` (`src/e2eTest/java/shell/support/`).
`InstalledShell.run` starts `${shell.installDir}/bin/java-shell` with these rules:

- The child environment is cleared. Only `JAVA_HOME` (the test JVM's `java.home`), `PATH` (`<helper bin>:/bin:/usr/bin`)
  and `HOME` (a temp directory) are set.
- Stdin is written and then closed. Stdout and stderr are read concurrently.
- The default timeout is 20 seconds. On timeout the process is killed and the test fails with an `AssertionError`
  whose message contains `did not exit within`. The wait after the kill is bounded too (10 seconds).

```java
InstalledShell.Result result = InstalledShell.run("echo hi\nexit\n", tempDir);
// result.stdout() is "$ hi\n$ ", result.stderr() is "", result.exitCode() is 0
```

Helper scripts (for example a fake `hang` command) go in a `bin` directory under the test's `@TempDir`. The
`run(stdin, tempDir)` overload creates `bin`, `home` and `work` there and puts `bin` first on `PATH`.

The smoke script below is a separate check and is not part of any suite.

The baseline smoke script drives the installed start script through the same cases as the original `src/Main.java`
and compares stdout, the stderr class and the exit code. It needs an absolute path to the launcher, because each case
runs in a fresh temporary directory:

```sh
./gradlew installDist
bash src/test/smoke/baseline-smoke.sh "$PWD/build/install/java-shell/bin/java-shell"
# prints PASS/FAIL per case and "ALL PASS"; exit 0 when every case matches
```

The four error cases (empty line, `cd` and `type` with no argument, EOF without `exit`) pin behavior that is currently
a crash (an uncaught exception with exit code 1). These are known bugs, not intended behavior. They are scheduled to be
fixed in a later milestone.

## Format

Formatting is enforced with Spotless and palantir-java-format 2.103.0 (4-space indent, 120 columns). It covers the Java
sources of all four source sets (`main`, `test`, `integrationTest`, `e2eTest`).

| Command | What it does |
|---|---|
| `./gradlew spotlessCheck` | Fails if any Java file is not formatted. Part of `./gradlew check` |
| `./gradlew spotlessApply` | Rewrites Java files in place to the formatted layout |

Run `./gradlew spotlessApply` before committing. Formatting changes layout only, not tokens.

## Compiler checks

Every Java compile task (`compileJava`, `compileTestJava`, `compileIntegrationTestJava`, `compileE2eTestJava`) runs:

- Error Prone 2.53.0 (Gradle plugin `net.ltgt.errorprone` 5.2.0), which reports likely bugs as compiler findings.
- javac with `-Xlint:all -Werror`. Every javac lint warning is an error.

A warning from either check fails the compile, so `./gradlew assemble`, `test`, and the other suites fail too. Check
the build with:

```sh
./gradlew compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava --rerun-tasks
```

Suppression convention:

- Fix the finding when the code is yours to change. Suppress only when the finding is wrong for this code or the fix
  belongs to a later milestone.
- Put `@SuppressWarnings("<Check>")` on the smallest element that needs it (a local variable or a method, not a class).
  Use the Error Prone check name (for example `DefaultCharset`) or the javac lint key. For Checkstyle, use the
  `checkstyle:` prefix and the check name (for example `@SuppressWarnings("checkstyle:NeedBraces")`).
- Add a `// TODO(M3): <reason>` comment above the annotation. The M3 milestone (the split of `Main`) removes the
  existing suppressions.
- Current suppressions: `DefaultCharset` and `StringSplitter` in `shell.Main` (`main`, `findPath`), and `UnusedVariable`
  on the stderr drain in `MainProcessIT`. The last one is in test code and has a comment explaining why the drain is
  needed. Checkstyle `NeedBraces` and `MultipleVariableDeclarations` on `shell.Main.tokenize`.

## Lint (Checkstyle)

Checkstyle 14.5.0 checks naming, imports, and braces/declarations for all four source sets. Its rules are in
`config/checkstyle/checkstyle.xml`. Layout (indent, line length, whitespace) is not checked here; Spotless and
palantir-java-format own it. Any violation fails the build (`maxWarnings = 0`).

| Command | What it does |
|---|---|
| `./gradlew checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest` | Runs Checkstyle on each source set. Part of `./gradlew check`. Does not run tests |

Rules enforced:

- One top-level type per file; no star imports; braces on every `if`/`else`/loop body; one variable per declaration.
- Naming: packages lowercase, types, methods, locals, parameters, lambda and catch parameters, record components,
  members, type parameters, constants (UPPER_SNAKE), and static variables. Enum constants are not checked yet.
- Method names: production methods must be plain camelCase. Test methods may use underscores between segments, in the
  `method_condition_result` form from `.agents/STYLE.md`. The rule is path-scoped: the strict form applies under
  `src/main/` only, and the underscore form applies under the test source sets only.

Suppressions: the same `@SuppressWarnings` convention as above, with the `checkstyle:` prefix. The only Checkstyle
suppression is on `Main.tokenize`, which has unbraced `if` bodies and a multi-variable declaration. That method is
scheduled for the M3 split.

## Project layout

```
build.gradle.kts            Gradle build (application plugin, Java 25 toolchain, main class shell.Main)
settings.gradle.kts         Project name (java-shell)
gradle/libs.versions.toml   Dependency and plugin versions (JUnit, AssertJ, Spotless, palantir-java-format, Error Prone, Checkstyle)
config/checkstyle/          Checkstyle rules (checkstyle.xml)
gradlew, gradlew.bat        Gradle wrapper (9.8.0)
src/main/java/shell/        Application code; entry point shell.Main
src/test/java/shell/        Unit tests
src/integrationTest/java/   Integration tests (suite integrationTest)
src/e2eTest/java/           End-to-end tests (suite e2eTest)
src/test/smoke/             baseline-smoke.sh (behavior pin for the start script)
.agents/, .claude/          Agent workflow files (not part of the product)
```

## Contributing

Code style and the test conventions are in `.agents/STYLE.md`. The build and test commands are in `.agents/PROJECT.md`.
