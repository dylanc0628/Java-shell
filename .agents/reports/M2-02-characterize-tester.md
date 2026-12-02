# M2-02 characterize (tester)
- Added `src/integrationTest/java/shell/support/ShellProcess.java` (harness: cleared env + given vars, cwd = temp dir, stdin written+closed, stdout/stderr drained concurrently, timeout -> kills process tree and throws AssertionError "shell did not exit within ...") and `src/integrationTest/java/shell/ReplIT.java` (11 tests, all `@Timeout(60)`).
- All pass on unmodified source (already green). `./gradlew test integrationTest spotlessCheck checkstyleTest checkstyleIntegrationTest --rerun-tasks`: BUILD SUCCESSFUL (spotlessApply used on test files only). Integration: ReplIT 11 + MainProcessIT 1 + SuiteWiringIT 1. No src/main changes.
- Observed behavior matches every AC; no discrepancies.

| AC | test | notes |
|---|---|---|
| AC1 | repl_exitOnly_printsSinglePromptWithoutNewline, repl_twoEchoes_printsPromptBeforeEachLine | |
| AC2 | repl_exit_endsWithCodeZeroAndEmptyStderr, repl_linesAfterExit_doNotRun, repl_exitWithArgument_stillExitsWithZero | |
| AC3 | repl_emptyLine_crashesWithIndexOutOfBounds | suspected-bug tag; class name + exit 1 + stdout `$ ` |
| AC4 | repl_whitespaceOnlyLine_crashesWithIndexOutOfBounds | suspected-bug tag |
| AC5 | repl_eofWithoutExit_crashesWithNoSuchElement | suspected-bug tag |
| AC6 | repl_lastLineWithoutNewline_runsBeforeEofCrash | suspected-bug tag (crash half) |
| AC7 | harness_emptyPathAndNoHome_typeLsIsNotFound; harness_shellThatDoesNotExit_isKilledAndFailsAtTimeout | latter: stdin `sleep 30\nexit\n`, 3s harness timeout, asserts AssertionError "did not exit"; sleep child killed via descendants (no orphan) |

## Proof each test can fail (test-file mutation, restored, green re-run)
Mutated expectations (e.g. extra `X` in expected stdout/stderr class, exit 3 instead of 0, `isNotEmpty` stderr, timeout test fed `exit\n` so no AssertionError): all 11 tests failed (9 in first batch, remaining 2 in second). Original restored; integration + spotless + checkstyle green.

## Suspected bugs (pinned, tagged `@Tag("suspected-bug")`)
AC3 empty line, AC4 whitespace-only line, AC5 EOF without exit, AC6 EOF after unterminated last line: all crash with exit 1 (IndexOutOfBounds / NoSuchElement).

## Install requests
None.
