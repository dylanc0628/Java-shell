# M1-INT red (tester) - all ACs already green, no files changed

- AC1 already green. `./gradlew test integrationTest e2eTest --rerun` exits 0, but `--rerun` only applies to the last task (e2eTest), so test and integrationTest showed UP-TO-DATE. I re-verified with `./gradlew cleanTest cleanIntegrationTest cleanE2eTest test integrationTest e2eTest`. All three tasks executed and the build exited 0.
  - test: shell.MainTokenizeSmokeTest (1 test)
  - integrationTest: shell.MainProcessIT (1), shell.SuiteWiringIT (1)
  - e2eTest: shell.SmokeE2ETest (4), shell.SuiteWiringE2ETest (1)
  - There are no failures, errors or skips, and each report holds only its own suite's classes.
- AC2 already green. The `--dry-run` command exits 0. A grep for `:test`, `:integrationTest` and `:e2eTest` finds no match.
- AC3 already green. `check --dry-run` lists :test, :integrationTest, :e2eTest, :spotlessCheck, :checkstyleMain, :checkstyleTest, :checkstyleIntegrationTest and :checkstyleE2eTest.
- AC4 already green. After `./gradlew clean`, build/install did not exist. `./gradlew e2eTest` then ran :startScripts, :installDist and :e2eTest, exited 0, and produced build/install/java-shell/bin/java-shell. The e2e report shows 5 tests with no failures.

No new test files were needed. Nothing needs fixing in build.gradle.kts.
