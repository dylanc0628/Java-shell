# M2-01 · regression · tester · attempt 1

**Result:** PASS

## Did
- Ran `./gradlew test integrationTest e2eTest --rerun-tasks` (all 10 tasks executed, no cache).

## Files changed
- none

## Commands run
```
./gradlew test integrationTest e2eTest --rerun-tasks  →  BUILD SUCCESSFUL in 12s, wall 12.2s
```

## Test timing (tester: regression / gate / baseline)
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit | 31 | 0 | 0 | 0.111 |
| Integration | 2 | 0 | 0 | 0.086 |
| E2E | 5 | 0 | 0 | 7.232 |
| **Total (wall clock)** | 38 | 0 | 0 | 12.2 |

Slowest classes:
1. shell.SmokeE2ETest (e2e) 7.229s
2. shell.MainProcessIT (integration) 0.080s
3. shell.MainTokenizeTest (unit) 0.065s

## Findings / diagnosis
- No failures.

## Hand-off
Next: orchestrator — log the timing row.
