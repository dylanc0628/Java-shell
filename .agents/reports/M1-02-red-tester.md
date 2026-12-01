# M1-02 red (tester)
- Criterion: AC1 (`./gradlew integrationTest` runs JUnit5+AssertJ tests in src/integrationTest/java that can reference shell.Main). Level: integration.
- Test: src/integrationTest/java/shell/SuiteWiringIT.java, `integrationSuite_canReferenceMainFromProductionCode` asserts Main.tokenize("echo hi") == [echo, hi].
- Run: `./gradlew integrationTest`
- Result: FAILED for the right reason:
  `Task 'integrationTest' not found in root project 'java-shell'.` BUILD FAILED.
- Next: developer adds the integrationTest suite (jvm-test-suite) to build.gradle.kts.
