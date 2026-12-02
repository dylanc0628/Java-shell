# M1-E1 fix tester 1 (Attempt 1/3)

Changes (test files only):
- src/e2eTest/java/shell/support/InstalledShell.java
  1. stdin is now written by a daemon thread (`feed`), so a payload larger than the pipe buffer cannot block the caller before `waitFor(timeout)`.
  2. After `destroyForcibly`, `waitFor` is bounded by KILL_TIMEOUT (10s); if the process still lives, an AssertionError says it did not exit within <timeout> and could not be killed within 10s.
- src/e2eTest/java/shell/SmokeE2ETest.java: added `launcher_largeStdinToShellThatNeverReads_failsWithinBoundedTime` (4 MiB stdin, shell that sleeps without reading, 2s timeout; expects AssertionError "did not exit within" in <15s).

Results: `./gradlew e2eTest spotlessCheck checkstyleE2eTest` BUILD SUCCESSFUL (Error Prone / -Werror clean; first attempt with CompletableFuture.runAsync tripped FutureReturnValueIgnored, so a Thread is used).

Fail proof: with the write made synchronous again (join the writer), the new test FAILED (hit its 60s timeout); restored, passes.
The bounded post-kill waitFor has no test: a process that survives SIGKILL cannot be produced portably; verified by review only.
