# M4-01 · regression · tester · attempt 1

**Result:** PASS

## Did
- Ran full regression suite across `test`, `integrationTest`, and `e2eTest` using Gradle's task-input cache.
- `:test` and `:integrationTest` were `UP-TO-DATE` (unchanged since `Step: test`); `:installDist` and `:e2eTest` executed and passed.
- Collected per-level counts, durations, and slowest executed test classes from `build/test-results/<suite>/*.xml`.

## Files changed
- `.agents/reports/M4-01-regression-tester.md`: regression report

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest  →  BUILD SUCCESSFUL (rc=0, wall=12.4s)
```

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit (`UP-TO-DATE`) | 105 | 0 | 0 | 0.0 |
| Integration (`UP-TO-DATE`) | 85 | 0 | 0 | 0.0 |
| E2E | 7 | 0 | 0 | 7.4 |
| **Total (wall clock)** | **197** | **0** | **0** | **12.4** |

Slowest 3 executed classes:
1. `shell.SmokeE2ETest` (`e2eTest`) — `7.188s`
2. `shell.ExternalCommandE2ETest` (`e2eTest`) — `0.123s`
3. `shell.NavigationE2ETest` (`e2eTest`) — `0.059s`
