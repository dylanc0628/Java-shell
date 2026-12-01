# M1-02 fix tester report 2

Edit: src/e2eTest/java/shell/SuiteWiringE2ETest.java, added `assertThat(installDir).as("system property shell.installDir").isNotNull();` right after reading the property.

Run: `./gradlew test integrationTest e2eTest --rerun-tasks` gave BUILD SUCCESSFUL.
- unit: 1 pass
- integration: 2 pass (1+1 across two classes)
- e2e: 1 pass

All acceptance criteria remain met.
