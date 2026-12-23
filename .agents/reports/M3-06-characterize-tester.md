# M3-06 · characterize · tester

**Result:** PASS

## Did
- Inspected `case "type"` in `src/main/java/shell/Main.java` and verified all observable branches against `src/integrationTest/java/shell/BuiltinsIT.java` (M2-03).
- Confirmed AC0 is completely pinned by 5 existing `type_*` tests in `BuiltinsIT`: all 5 builtins (`echo`, `exit`, `type`, `pwd`, `cd`), executable on `PATH`, unknown name (`<name>: not found` on stdout), extra arguments ignored, and no-argument crash (`IndexOutOfBoundsException`, exit code 1, tagged `@Tag("suspected-bug")`).
- Ran `integrationTest` via `gw.sh` and confirmed all 11 tests in `BuiltinsIT` (and the full integration suite) pass.

## Files changed
- none

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh integrationTest  →  BUILD SUCCESSFUL (UP-TO-DATE; BuiltinsIT: 11 passed, 0 failed, 0 skipped)
```

## Findings / diagnosis
- Characterization pin for suspected bug (scheduled for M4-04): `BuiltinsIT#type_noArgument_crashesWithIndexOutOfBounds` (`@Tag("suspected-bug")`) pins the uncaught `IndexOutOfBoundsException` when `type` is invoked with no argument.
