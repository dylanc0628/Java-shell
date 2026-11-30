# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## Unreleased

### Added
- Gradle build (wrapper 9.8.0, Kotlin DSL, `application` plugin, Java 25 toolchain). Main class `shell.Main`,
  start script `build/install/java-shell/bin/java-shell` from `./gradlew installDist`.
- Unit test suite (`./gradlew test`) with JUnit 5 and AssertJ.
- `src/test/smoke/baseline-smoke.sh`: behavior pin for the start script (stdout, stderr class, exit code) for the main
  session and the four error cases.
- `README.md` with build, run, and test instructions, and `CHANGELOG.md`.

### Changed
- Source moved from `src/Main.java` (`package src`) to `src/main/java/shell/Main.java` (`package shell`). No other
  change to the code.

### Known issues
- Empty line, `cd` with no argument, and `type` with no argument throw an uncaught `IndexOutOfBoundsException`
  (exit code 1). EOF without `exit` throws an uncaught `NoSuchElementException` (exit code 1). Pinned by the smoke
  script; scheduled for fixing in M4.
