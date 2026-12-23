# M3 · gate · tester · attempt 1

**Result:** PASS

## Did
- Ran the full uncached M3 milestone gate across `test`, `integrationTest`, and `e2eTest` with `--rerun-tasks`.
- Verified all 195 tests across all three levels pass with 0 failures and 0 skipped.
- Aggregated per-level XML durations and identified the 3 slowest executed test classes.

## Files changed
- `.agents/reports/M3-gate-tester.md`: recorded M3 milestone gate results and timings.

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest --rerun-tasks  →  BUILD SUCCESSFUL (rc=0, wall=16.0s, 195 passed, 0 failed, 0 skipped)
```

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit | 103 | 0 | 0 | 0.3 |
| Integration | 85 | 0 | 0 | 6.8 |
| E2E | 7 | 0 | 0 | 7.6 |
| **Total (wall clock)** | **195** | **0** | **0** | **16.0** |

Slowest 3 classes:
- `shell.SmokeE2ETest` (`e2eTest`): 7.23s
- `shell.ReplIT` (`integrationTest`): 3.43s
- `shell.PathLookupIT` (`integrationTest`): 1.32s
