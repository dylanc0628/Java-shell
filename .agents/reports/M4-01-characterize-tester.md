# M4-01 · characterize · tester · attempt 1

**Result:** PASS

## Did
- Verified AC0 is already pinned in `src/integrationTest/java/shell/ReplIT.java` by two `@Tag("suspected-bug")` characterization tests from M2-02:
  - `repl_emptyLine_crashesWithIndexOutOfBounds` (M2-02 AC3: `"\n"` → `IndexOutOfBoundsException`, exit code 1, stdout `"$ "`)
  - `repl_whitespaceOnlyLine_crashesWithIndexOutOfBounds` (M2-02 AC4: `"   \t \n"` → `IndexOutOfBoundsException`, exit code 1, stdout `"$ "`)
- Confirmed zero gaps in AC0 coverage; no test files were modified (M4-01 is `Risk: normal`, so `developer` implements first).
- Ran `.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest` and verified all unit (103) and integration (85) tests pass.

## Files changed
- `.agents/reports/M4-01-characterize-tester.md`: characterize checkpoint report

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest  →  BUILD SUCCESSFUL (test: 103 passed, integrationTest: 85 passed; 0 failed, 0 skipped; UP-TO-DATE)
```

## Hand-off
Next: developer — implement M4-01 AC1–AC3 in `src/main/java/shell/Shell.java` (`Step: implement`).
