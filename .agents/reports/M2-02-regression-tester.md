# M2-02 · regression · tester · attempt 1

**Result:** PASS

## Did
- Ran `./gradlew test integrationTest e2eTest --rerun-tasks` (10 tasks executed, no cache).

## Files changed
- none

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit | 31 | 0 | 0 | 0.133 |
| Integration | 13 | 0 | 0 | 3.547 |
| E2E | 5 | 0 | 0 | 7.225 |
| **Total (wall clock)** | 49 | 0 | 0 | 15.9 |

Slowest classes:
1. shell.SmokeE2ETest (e2e) 7.221s
2. shell.ReplIT (integration) 3.462s
3. shell.MainProcessIT (integration) 0.080s

## Findings / diagnosis
- No failures. Integration grew 2 -> 13 tests (ReplIT); total time 12.2s -> 15.9s (+30%, from ReplIT subprocess startups).

## Hand-off
Next: orchestrator, log the timing row.
