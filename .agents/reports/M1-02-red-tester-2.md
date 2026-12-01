# M1-02 red 2 (tester)
- Criterion: AC2 (integration). Test: src/integrationTest/java/shell/MainProcessIT.java `mainProcess_exitCommand_printsPromptAndExitsZero` (spawns java -cp ${shell.classpath} shell.Main, stdin `exit\n`, expects exit 0, stdout `$ `; @Timeout, drained streams, destroyForcibly).
- Run: `./gradlew integrationTest` -> 2 tests, 1 failed (MainProcessIT, AssertionError at line 18: system property shell.classpath is blank/unset). SuiteWiringIT (AC1) still passes.
- Right reason: property not set. Next: developer sets systemProperty("shell.classpath", ...) on integrationTest.
