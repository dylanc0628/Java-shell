# M1-02 fix tester report
Changes (test files only, no change to what is checked):
- MainProcessIT.java: imports InputStream, OutputStream, UncheckedIOException; stdin written via try-with-resources; finally destroys process only if alive, then closes stdout/stderr streams.
- SuiteWiringE2ETest.java: removed redundant isNotNull() (Path.of(null) still fails the test).
Result: `./gradlew test integrationTest e2eTest --rerun-tasks` BUILD SUCCESSFUL. unit 1, integration 2, e2e 1, 0 failures.
