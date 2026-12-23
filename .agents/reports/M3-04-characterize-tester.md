# M3-04 · characterize · tester

**Result:** PASS

## Did
- Inspected `exit`, `echo`, and `pwd` in `src/main/java/shell/Main.java` (lines 28–30, 47): each is a single branchless statement with no unpinned observable branches.
- Verified `exit` characterization pins in `ReplIT` (M2-02): prompt-only stdout (`repl_exitOnly_printsSinglePromptWithoutNewline`), exit code 0 and empty stderr (`repl_exit_endsWithCodeZeroAndEmptyStderr`), subsequent lines skipped (`repl_linesAfterExit_doNotRun`), and ignored arguments (`repl_exitWithArgument_stillExitsWithZero`).
- Verified `echo` characterization pins in `BuiltinsIT` (M2-03) and `ReplIT`: empty argument list (`echo_noArguments_printsEmptyLine`), single-space joining (`echo_extraSpaces_collapsesToSingleSpaces`, `repl_twoEchoes_printsPromptBeforeEachLine`), quoted arguments (`echo_quotedArguments_keepInnerSpacesAndEscapedQuote`), and preserved empty middle argument (`echo_emptyQuotedArgument_isKeptAsEmptyArgument`).
- Verified `pwd` characterization pins in `BuiltinsIT` (M2-03): prints current directory (`pwd_atStart_printsStartingDirectoryAsGiven`) and ignores extra arguments (`pwd_withArgument_ignoresArgument`).
- Confirmed all 69 integration tests pass via `gw.sh integrationTest` (`ReplIT` 11/11, `BuiltinsIT` 11/11); no new characterization tests required for AC0.

## Files changed
- none

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh integrationTest  →  BUILD SUCCESSFUL (UP-TO-DATE; 69 passed, 0 failed, including ReplIT 11/11 and BuiltinsIT 11/11)
```
