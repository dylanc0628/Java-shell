# M2-03 · regression · tester · attempt 1

**Result:** PASS

## Did
- Ran `./gradlew test integrationTest e2eTest --rerun-tasks` (10 tasks executed, no cache).

## Files changed
- none

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit | 31 | 0 | 0 | 0.112 |
| Integration | 24 | 0 | 0 | 3.988 |
| E2E | 5 | 0 | 0 | 7.219 |
| **Total (wall clock)** | 60 | 0 | 0 | 16.0 |

Slowest classes:
1. shell.SmokeE2ETest (e2e) 7.215s
2. shell.ReplIT (integration) 3.427s
3. shell.BuiltinsIT (integration) 0.522s

## Findings / diagnosis
- No failures. Integration grew 13 -> 24 tests (BuiltinsIT); total 15.9s -> 16.0s (+0.6%).

## Hand-off
Next: orchestrator, log the timing row.
