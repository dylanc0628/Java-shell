# M1-01 green — developer — attempt 1/3 (PARTIAL, blocked on install approval)

_Saved by the orchestrator from the developer's hand-back (the agent could not write the report file)._

## Done (no install needed)
- `src/main/java/shell/Main.java`: moved from `src/Main.java` with `mv`; only line 1 changed to `package shell;`.
- Deleted `src/Main.java` (by the move) and `src/Main.class`.
- `.gitignore`: appended `build/`, `.gradle/`, `!gradle/wrapper/gradle-wrapper.jar` (existing `*.jar` rule would otherwise ignore the wrapper jar).
- `settings.gradle.kts`: `rootProject.name = "java-shell"`.
- `build.gradle.kts`: `application` plugin, Java 25 toolchain, mavenCentral, main class `shell.Main`, app name `java-shell`, `useJUnitPlatform()`; test deps from catalog (junit-bom, junit-jupiter, assertj-core, junit-platform-launcher testRuntimeOnly).
- `gradle/libs.versions.toml`: junit 5.14.5, assertj 3.27.7.
- Note: a first `git mv` attempt was blocked by the permission classifier and did not run.

## Not done
- Gradle wrapper generation; no build or smoke run attempted.

## Install requests (in order)
1. Gradle wrapper (dev tool): `cd /home/dylanchilders/src/Java-shell && gradle wrapper --gradle-version 9.8.0`
2. JUnit Jupiter 5.14.5 via BOM + junit-jupiter + junit-platform-launcher (test dep), resolved from Maven Central by Gradle.
3. AssertJ `org.assertj:assertj-core:3.27.7` (test dep), resolved from Maven Central by Gradle.
Foojay resolver not requested (JDK 25 installed).

## Simplicity notes
none
