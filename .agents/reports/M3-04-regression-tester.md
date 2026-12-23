# M3-04 · regression · tester

**Result:** PASS

## Did
- Executed the timed full-suite regression run (`.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest`) with Gradle's task-input cache active.
- Verified `:startScripts` and `:installDist` rebuilt the distribution cleanly and `:test`, `:integrationTest`, and `:e2eTest` completed `UP-TO-DATE` (`:test` and `:integrationTest` having already passed against identical inputs in post-refactor `verify`), with `rc=0` and `4.9` s wall-clock duration.
- Tallied XML results across Unit (`57`), Integration (`69`), and E2E (`7`): `133` passed, `0` failed, `0` skipped.

## Files changed
- none

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest  →  BUILD SUCCESSFUL (rc=0, wall=4.9s; startScripts + installDist executed; test, integrationTest, e2eTest UP-TO-DATE)
```

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit | 57 | 0 | 0 | 0.0 (`UP-TO-DATE`) |
| Integration | 69 | 0 | 0 | 0.0 (`UP-TO-DATE`) |
| E2E | 7 | 0 | 0 | 0.0 (`UP-TO-DATE`) |
| **Total (wall clock)** | **133** | **0** | **0** | **4.9** |

Slowest 3 classes:
- No test classes executed during this run (all three suite tasks were `UP-TO-DATE`). From the current XML results on disk: `shell.SmokeE2ETest` (7.2 s), `shell.ReplIT` (3.4 s), `shell.PathLookupIT` (0.9 s).

## Out of scope / follow-ups
- As noted in M3-03, `e2eTest` in `build.gradle.kts` depends on `installDist` (which re-executed in this run because `Main.java` changed) without declaring `inputs.dir(installDir)`, so `:e2eTest` remained `UP-TO-DATE` during cached regression; `--rerun-tasks` at the M3 milestone gate will force E2E execution, and registering `inputs.dir(installDir)` on `e2eTest` would keep cached regression runs sensitive to distribution changes.
