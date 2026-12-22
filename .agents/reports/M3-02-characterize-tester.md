# M3-02 characterize (tester)
AC0 confirmed: the PATH lookup (`Main.findPath`) is pinned by `PathLookupIT` (M2-05, 13 tests) and the M2-03 `type` tests. I added 4 tests to close gaps that AC4/AC5 depend on. All were already green. No src/main changes.

## Pinning map
| Behavior | Test (src/integrationTest/java/shell/PathLookupIT.java) |
|---|---|
| First match in PATH order, absolute path printed (AC1, AC5) | lookup_commandInTwoPathDirs_typeReportsFirstDir, ..._executionRunsFirstDir |
| Non-executable and directory skipped; not found (AC2) | lookup_nonExecutableFileInEarlierDir_isSkipped, lookup_directoryNamedLikeCommandInEarlierDir_isSkipped, lookup_onlyNonExecutableFileOrDirectory_reportsNotFound |
| PATH unset / empty (AC3) | lookup_pathUnset_typeAndExecutionReportNotFound, lookup_emptyPathValue_doesNotFindExecutableInWorkingDirectory |
| Empty leading/middle/trailing entries do not search cwd (AC4, AC6 split semantics) | lookup_leadingEmptyEntry_..., lookup_middleEmptyEntry_..., lookup_trailingEmptyEntry_... |
| Names with `/` joined to each PATH dir (AC4, suspected bug, M4-06) | lookup_dotSlashName..., lookup_absolutePathName_isJoinedToPathDirAndNotFound, lookup_absolutePathName_typeFindsItUnderPathDir... |

## Gaps filled (new, 4 tests)
- lookup_emptyEntryWithRelativeSlashName_resolvesAgainstFilesystemRoot: with PATH `:<dir>`, `type bin/sh` prints `bin/sh is /bin/sh`. This is the key AC4 trap: `new File("", "bin/sh")` resolves against `/`, while `Path.resolve("")` would give the relative `bin/sh` (not found). Using `Path.resolve` here would change behavior, so it must go to the human or be emulated. Depends on the host having an executable `/bin/sh`, which is standard.
- lookup_relativePathEntry_typePrintsEntryResolvedAgainstWorkingDirectory: PATH `rel` prints `<realcwd>/rel/hello` and runs it.
- lookup_entryWithTrailingAndDoubleSlashes_typePrintsNormalizedPath: PATH `<dir>//` prints `<dir>/hello`.
- lookup_entryWithDotSegment_typePrintsDotSegmentUnnormalized: PATH `<dir>/./` prints `<dir>/./hello`. `getAbsolutePath()` does not remove `.`. `Path.toAbsolutePath()` also keeps it, but `normalize()` would break it, so don't normalize.

## Proof each new test can fail
Mutated expectations (4 of 4 failed), then restored. `integrationTest --tests shell.PathLookupIT`: 17/17 pass. spotlessCheck and checkstyleIntegrationTest pass.

## Notes for the developer
- AC4 and AC5 byte-identity: replicate `new File(dir, cmd).getAbsolutePath()`. Do not normalize. Do not use `Path.resolve` for an empty dir entry or an absolute cmd.
- Suspected bugs remain as pinned in M2-05 (slash names); M4-06 changes them.

## Install requests
None.
