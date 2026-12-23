# M3-09 · regression · tester · attempt 1

**Result:** PASS

## Did
- Ran the full regression suite across `test`, `integrationTest`, and `e2eTest` with Gradle's task-input cache active.
- `:installDist` and `:e2eTest` executed after the `Main`/`Shell` changes; `:test` and `:integrationTest` were `UP-TO-DATE` from the prior passing run.
- All 191 tests across all three levels passed with 0 failures and 0 skipped.

## Files changed
- none

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest  →  BUILD SUCCESSFUL (rc=0, wall clock 12.2s)
```

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit | 103 | 0 | 0 | 0.0 (UP-TO-DATE) |
| Integration | 81 | 0 | 0 | 0.0 (UP-TO-DATE) |
| E2E | 7 | 0 | 0 | 7.4 |
| **Total (wall clock)** | **191** | **0** | **0** | **12.2** |

Slowest 3 executed classes:
1. `shell.SmokeE2ETest` — 7.2s (4 tests)
2. `shell.ExternalCommandE2ETest` — 0.1s (1 test)
3. `shell.NavigationE2ETest` — 0.1s (1 test)
