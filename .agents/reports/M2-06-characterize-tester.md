# M2-06 characterize (tester)
- Added `src/integrationTest/java/shell/ExternalCommandIT.java` (7 tests, all `@Timeout(60)`, via `ShellProcess`). All pass on unmodified source (already green). No src/main changes.
- `./gradlew test integrationTest spotlessCheck checkstyleIntegrationTest --rerun-tasks`: BUILD SUCCESSFUL. Unit 31/31, integration 59/59 (ExternalCommandIT 7). `spotlessApply` was run once, on my new file only, to fix formatting.

| AC | test |
|---|---|
| AC1 | external_quotedArgument_isPassedAsOneArgument (2 args: `a b`, `c`) |
| AC2 | external_afterCd_runsInCanonicalSubdirectory (helper `pwd` = canonical `sub`) |
| AC3 | external_childOutput_appearsOnShellStdoutAndStderrBetweenPrompts (stdout `$ out\n$ `, stderr `err\n`) |
| AC4 | external_environment_isInheritedByChild |
| AC5 | external_nonZeroExitCode_isIgnoredAndShellContinues (exit 0, next command runs) |
| AC6 | external_unknownCommand_reportsNotFoundOnStdout |
| AC7 | external_badInterpreter_reportsFailedToExecuteOnStdoutAndContinues |

## Proof each can fail
Mutated the stdout expectation in all 7 tests: 7/7 failed. Original restored; both levels green again.

## Suspected bugs
None found. (Observation: `cd sub` prints nothing, so AC2 stdout is `$ $ <dir>\n$ `.) Child stdin not pinned, per Notes.

## Install requests
None.
