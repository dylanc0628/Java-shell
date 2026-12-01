# M1-03 green developer: Install request only (not a counted attempt)

No files were edited, apart from this report. Versions come from the Gradle Plugin Portal and Maven Central metadata. Nothing was downloaded or added.

## Install request
- Name: Spotless Gradle plugin `com.diffplug.spotless`, version 8.12.0 (latest release)
- Name: palantir-java-format `com.palantir.javaformat:palantir-java-format`, version 2.103.0 (latest release)
- Purpose: Format Java sources and check formatting in the build (`spotlessCheck` and `spotlessApply`), as M1-03 requires.
- Type: dev tool only. It is a build plugin. Nothing is added to the runtime or test classpath.
- Alternatives considered:
  - Ladder rungs 2-5: the codebase, the stdlib and the Gradle toolchain have no formatter, and no approved dependency provides one.
  - google-java-format via Spotless: needs the same plugin and does not match the palantir choice in the subtask.
  - The standalone palantir Gradle plugin `com.palantir.java-format`: a heavier setup with its own plugin. Spotless is the standard way to enforce this.
- Compatibility: not run. Spotless 8.x supports Gradle 7.3 and later, so Gradle 9.8.0 should be fine. Spotless passes the required `--add-exports` flags to palantir itself. Palantir 2.103.0 is recent, so I expect it to parse the Java 25 sources. The tester should confirm this when running the build.

## Exact changes I would make
`gradle/libs.versions.toml`:
```
[versions]
spotless = "8.12.0"
palantir-java-format = "2.103.0"

[plugins]
spotless = { id = "com.diffplug.spotless", version.ref = "spotless" }
```
The `palantir-java-format` version entry is read from the catalog in build.gradle.kts as `libs.versions.palantir.java.format.get()`.

`build.gradle.kts`:
```
plugins {
    application
    `jvm-test-suite`
    alias(libs.plugins.spotless)
}

spotless {
    java {
        palantirJavaFormat(libs.versions.palantir.java.format.get())
    }
}
```
- Spotless's default Java target is all Java source sets. That includes the integrationTest and e2eTest suites.
- `spotlessCheck` is attached to `check` automatically.
- Existing sources would need a one-time `./gradlew spotlessApply`. The developer would run that as a build step.
- Approved command to record in PROJECT.md: add the two versions above to the version catalog. No package-manager install is needed. Gradle resolves both from the Plugin Portal and Maven Central on the next build.

## Simplicity notes
None. This is the minimal wiring.
