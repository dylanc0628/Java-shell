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

```sh
./gradlew test            # unit tests (JUnit 5 + AssertJ, src/test/java)
```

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

## Project layout

```
build.gradle.kts            Gradle build (application plugin, Java 25 toolchain, main class shell.Main)
settings.gradle.kts         Project name (java-shell)
gradle/libs.versions.toml   Dependency versions (JUnit, AssertJ)
gradlew, gradlew.bat        Gradle wrapper (9.8.0)
src/main/java/shell/        Application code; entry point shell.Main
src/test/java/shell/        Unit tests
src/test/smoke/             baseline-smoke.sh (behavior pin for the start script)
.agents/, .claude/          Agent workflow files (not part of the product)
```

## Contributing

Code style and the test conventions are in `.agents/STYLE.md`. The build and test commands are in `.agents/PROJECT.md`.
