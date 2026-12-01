# M1-02 red tester-4 (AC4: each suite runs only its own tests)
Result: already green (no new test needed; build-wiring criterion checked via Gradle).
Command: rm -rf build/test-results; ./gradlew test integrationTest e2eTest --rerun-tasks  -> BUILD SUCCESSFUL
Evidence (build/test-results/<suite>/*.xml):
- test: shell.MainTokenizeSmokeTest only
- integrationTest: shell.MainProcessIT, shell.SuiteWiringIT only
- e2eTest: shell.SuiteWiringE2ETest only
No cross-suite classes. Source dirs match: src/test, src/integrationTest, src/e2eTest.
Note: plain `--rerun` only reran e2eTest (applies to last task); used --rerun-tasks for real evidence.
Open: AC5, AC6 not checked here.
