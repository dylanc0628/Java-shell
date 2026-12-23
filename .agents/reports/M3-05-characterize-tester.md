# M3-05 · characterize · tester

**Result:** PASS

## Did
- Inspected the `cd` branch in `src/main/java/shell/Main.java` against `src/integrationTest/java/shell/CdIT.java` (M2-04).
- Confirmed all 15 tests in `CdIT` completely pin every observable branch and edge case of `cd` (absolute, relative, `..`, `.`/`..` normalization, symlinks, `~`, `~/x`, `~x`, missing dir, regular file, missing dir under `~/`, extra args, and the 3 `@Tag("suspected-bug")` cases: missing arg `IndexOutOfBoundsException`, `cd ~` with unset `HOME` `NullPointerException`, and `cd ~/x` with unset `HOME` printing `cd: null/x: No such file or directory`).
- Confirmed the `IOException` catch branch (`<arg> failed to execute`) is explicitly noted in M3-05 as not reliably testable; no additional characterization test was needed.
- Ran `CdIT` and the full `integrationTest` suite; all passed.

## Files changed
- `.agents/reports/M3-05-characterize-tester.md`: characterization checkpoint report (no test files modified)

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh integrationTest --tests shell.CdIT  →  PASS (15/15 in shell.CdIT)
.agents/plugins/tdd-workflow/scripts/gw.sh integrationTest                     →  PASS (all integration tests green)
```

## Findings / diagnosis
- Suspected bugs pinned by `CdIT` (`@Tag("suspected-bug")`, preserved until M4):
  - `cd_noArgument_crashesWithIndexOutOfBounds`
  - `cd_tildeWithHomeUnset_crashesWithNullPointerException`
  - `cd_tildeSlashWithHomeUnset_reportsNullPathWithoutCrashing`
