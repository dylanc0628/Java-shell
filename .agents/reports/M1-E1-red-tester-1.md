# M1-E1 red tester-1: already green

Level: e2e. Criterion: AC1 (E1).

Files added:
- src/e2eTest/java/shell/support/InstalledShell.java (launcher)
- src/e2eTest/java/shell/SmokeE2ETest.java (`startScript_echoThenExit_printsEchoedTextAndExitsZero`, @Timeout(60))

Result: `./gradlew e2eTest` passes on first run (already green; installDist ran first). spotlessCheck, checkstyleE2eTest pass; compile has no warnings.

Fail proof: expected stdout changed to `$ hix\n$ ` -> e2eTest failed on the stdout assertion; reverted, green again.

AC2 coverage by launcher:
- Env cleared, only JAVA_HOME (test JVM java.home), PATH (helperBin:/bin:/usr/bin), HOME set: covered.
- Timeout: waitFor with timeout (default 20s), destroyForcibly, AssertionError naming stdin and stdout so far: implemented, but NOT yet exercised by a test (no hung-shell test written; one would need a stdin-never-closed or sleeping shell).
- Streams drained concurrently; stdin written then closed.

API: `InstalledShell.run(stdin, tempDir)`, `run(stdin, workDir, helperBinDir, home[, timeout])`, returns record Result(stdout, stderr, exitCode).

Assumption: only AC1 test written per one-test rule; AC2 timeout path unverified by test.
