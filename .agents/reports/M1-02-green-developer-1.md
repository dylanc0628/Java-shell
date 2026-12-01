# M1-02 green developer 1 (Attempt 1/3)
Changed build.gradle.kts: added `jvm-test-suite` plugin and `testing.suites.register<JvmTestSuite>("integrationTest")` (JUnit Jupiter, implementation(project()), junit bom, assertj, launcher runtime).
Build: `./gradlew assemble integrationTestClasses` succeeded. Tests not run.
Not done (per scope): shell.classpath, e2eTest, check wiring.
