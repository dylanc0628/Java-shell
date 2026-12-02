# M2-04 characterize (tester)
- Added `src/integrationTest/java/shell/CdIT.java` (15 tests, all `@Timeout(60)`, using `ShellProcess`). All pass on unmodified source (already green). No src/main changes.
- `./gradlew test integrationTest --rerun-tasks`: BUILD SUCCESSFUL. Unit 31/31, integration 39/39 (CdIT 15 + 24 earlier). spotlessCheck and checkstyleIntegrationTest also pass.

| AC | tests |
|---|---|
| AC1 | cd_absoluteDirectory_printsNothingAndPwdShowsCanonicalPath |
| AC2 | cd_relativeDirectory_resolvesAgainstCurrentDirectory, cd_dotDot_goesToCanonicalParent, cd_pathWithDotAndDotDotSegments_isCanonicalized |
| AC3 | cd_symlinkToDirectory_pwdShowsRealPath |
| AC4 | cd_tilde_goesToCanonicalHome, cd_tildeSlashSubdirectory_goesToHomeSubdirectory, cd_tildeFollowedByName_isPlainRelativePath |
| AC5 | cd_missingDirectory_..., cd_regularFile_... (stdout, dir unchanged, stderr empty), cd_missingDirectoryUnderTilde_showsExpandedPathInMessage |
| AC6 | cd_extraArguments_onlyFirstArgumentCounts |
| AC7 | cd_noArgument_crashesWithIndexOutOfBounds (`suspected-bug`: IndexOutOfBoundsException on stderr, exit 1, stdout `$ `) |
| AC8 | cd_tildeWithHomeUnset_crashesWithNullPointerException (`suspected-bug`, exit 1, stdout `$ `); cd_tildeSlashWithHomeUnset_reportsNullPathWithoutCrashing (`suspected-bug`: `cd: null/x: No such file or directory` on stdout, exit 0) |

## Proof each can fail
Mutated all expectations (stdout prefix, exit 1 -> 2, exception names, message text): all 15 failed. Original restored; both levels green again.

## Suspected bugs
AC7 (no-arg crash), AC8 (HOME unset: NPE for `cd ~`; literal `null/x` path for `cd ~/x`). Observed exactly as predicted in the ACs.

## Assumptions
- Failing-cd tests compare `pwd` to the raw temp dir path (the shell's unchanged start dir, printed as given), as in M2-03's pwd test; success cases compare with `toRealPath()`.

## Install requests
None.
