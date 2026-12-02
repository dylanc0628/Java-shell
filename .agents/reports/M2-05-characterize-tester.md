# M2-05 characterize (tester)
- Added `src/integrationTest/java/shell/PathLookupIT.java` (13 tests, all `@Timeout(60)`, via `ShellProcess`). All pass on unmodified source (already green). No src/main changes.
- `./gradlew test integrationTest spotlessCheck checkstyleIntegrationTest --rerun-tasks`: success. Unit 31/31, integration 52/52 (PathLookupIT 13).

| AC | tests |
|---|---|
| AC1 | lookup_commandInTwoPathDirs_typeReportsFirstDir, ..._executionRunsFirstDir |
| AC2 | lookup_nonExecutableFileInEarlierDir_isSkipped, lookup_directoryNamedLikeCommandInEarlierDir_isSkipped, lookup_onlyNonExecutableFileOrDirectory_reportsNotFound |
| AC3 | lookup_pathUnset_typeAndExecutionReportNotFound (`ls: not found`, `ls: command not found`, stdout, exit 0) |
| AC4 | lookup_emptyPathValue_..., lookup_leadingEmptyEntry_..., lookup_middleEmptyEntry_..., lookup_trailingEmptyEntry_... (cwd executable not found; later PATH entries still work) |
| AC5 (`suspected-bug`) | lookup_dotSlashName..._reportsNotFound, lookup_absolutePathName_isJoinedToPathDirAndNotFound, lookup_absolutePathName_typeFindsItUnderPathDirWhenSameRelativeLocationExists |

## Proof each can fail
Mutated expectations (message texts, output) across the file: 13/13 failed. Original restored; both levels green again.

## Suspected bugs (characterization: suspected bug, tagged `suspected-bug`)
AC5: names containing `/` are joined to each PATH dir: `./hello` and `/bin/sh` are `not found` / `command not found`; with `<PATH dir>/bin/sh` present, `type /bin/sh` reports `/bin/sh is <dir>/bin/sh`. Fix is M4-06.

## Observations / assumptions
- AC4 matches the code analysis: `new File("", cmd)` resolves against `/`, so empty entries never find the cwd executable. Observed: not found, as the AC predicted. Empty value `PATH=` behaves the same. Trailing empty entries are dropped by `String.split`.
- Execution of `/bin/sh` with a PATH dir holding `bin/sh` was not pinned for the "found" case: it ran the real /bin/sh (shares stdin with the shell) and consumed the remaining input, which is non-deterministic. Only `type` is pinned there.
- Where the shell actually runs a found command, it uses ProcessBuilder with the bare name (not the resolved path); not pinned beyond the AC1 output.

## Install requests
None.
