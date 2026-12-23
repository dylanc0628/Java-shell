# M3-08 · regression · tester · attempt 1

**Result:** PASS

## Did
- Ran the full regression suite across all three levels (`test`, `integrationTest`, `e2eTest`) with Gradle task-input caching active (`installDist` and `e2eTest` executed; `test` and `integrationTest` were `UP-TO-DATE` after post-refactor verify).
- Verified all 183 tests across unit, integration, and E2E suites passed with 0 failures and 0 skipped.

## Files changed
- none

## Commands
```
start=$(date +%s.%N); .agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest; rc=$?; end=$(date +%s.%N)  →  BUILD SUCCESSFUL (rc=0, wall=13.6s)
```

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit (`test`, UP-TO-DATE) | 95 | 0 | 0 | 0.0 |
| Integration (`integrationTest`, UP-TO-DATE) | 81 | 0 | 0 | 0.0 |
| E2E (`e2eTest`) | 7 | 0 | 0 | 7.4 |
| **Total (wall clock)** | **183** | **0** | **0** | **13.6** |

Slowest 3 executed classes:
1. `shell.SmokeE2ETest` (`e2eTest`): 7.18s
2. `shell.ExternalCommandE2ETest` (`e2eTest`): 0.12s
3. `shell.NavigationE2ETest` (`e2eTest`): 0.06s
