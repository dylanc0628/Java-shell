# M1-02 red tester 3 (AC3, e2e)
Test: src/e2eTest/java/shell/SuiteWiringE2ETest.java `e2eSuite_installDirPointsAtInstalledStartScript`
Checks system property shell.installDir ends with build/install/java-shell and bin/java-shell exists and is executable.
Run: ./gradlew e2eTest
Result: FAILED for the right reason:
  Task 'e2eTest' not found in root project 'java-shell'. Some candidates are: 'test'.
