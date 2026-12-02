# M2-03 characterize (tester)
- Added `src/integrationTest/java/shell/BuiltinsIT.java` (11 tests, all `@Timeout(60)`, using `ShellProcess`). All pass on unmodified source (already green). No src/main changes.
- `./gradlew integrationTest spotlessCheck checkstyleTest checkstyleIntegrationTest --rerun-tasks`: BUILD SUCCESSFUL (spotlessApply used on the test file). Integration total now 24 (BuiltinsIT 11, ReplIT 11, MainProcessIT 1, SuiteWiringIT 1).
- Observed behavior matches every AC; no discrepancies.

| AC | test |
|---|---|
| AC1 | echo_noArguments_printsEmptyLine, echo_extraSpaces_collapsesToSingleSpaces, echo_quotedArguments_keepInnerSpacesAndEscapedQuote, echo_emptyQuotedArgument_isKeptAsEmptyArgument |
| AC2 | type_eachBuiltinName_reportsShellBuiltin |
| AC3 | type_executableOnPath_reportsAbsolutePath |
| AC4 | type_unknownName_printsNotFoundOnStdout (stdout + empty stderr) |
| AC5 | type_extraArguments_onlyFirstArgumentCounts |
| AC6 | type_noArgument_crashesWithIndexOutOfBounds (`@Tag("suspected-bug")`: stderr contains IndexOutOfBoundsException, exit 1, stdout `$ `) |
| AC7 | pwd_atStart_printsStartingDirectoryAsGiven, pwd_withArgument_ignoresArgument |

## Proof each can fail
Mutated all expectations (prefixed expected stdout with `X`, exit 1 -> 2, exception name -> ZzzException): all 11 failed. Original restored; full check green again.

## Suspected bugs
AC6 only (`type` with no argument crashes, exit 1).

## Install requests
None.
