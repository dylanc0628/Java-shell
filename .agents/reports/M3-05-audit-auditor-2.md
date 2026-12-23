# M3-05 · audit · auditor · attempt 2

**Result:** PASS

## Did
- Re-checked blocking finding `AUD-01` in `CdCommand.java` and the newly added unit tests in `CdCommandTest.java`.
- Confirmed `InvalidPathException` from `state.currentDir().resolve(target)` now falls through to `"cd: " + target + ": No such file or directory\n"` on `io.out()` with `state.currentDir()` unchanged, while preserving `IOException` (`<target> failed to execute`) and `NullPointerException` on `cd ~` when `HOME` is absent (AC4).
- Confirmed Javadoc and both NUL-byte unit tests (`"bad\0dir"` and `"~/bad\0dir"`) accurately cover the contract.

## Files changed
- `.agents/reports/M3-05-audit-auditor-2.md`: re-check audit report

## Findings / diagnosis
- Blocking: none (`AUD-01` resolved).
- Advisory: `AUD-02` carried over from attempt 1 without change.
