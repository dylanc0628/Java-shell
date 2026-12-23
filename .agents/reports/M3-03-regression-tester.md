# M3-03 · regression · tester

**Result:** PASS

## Did
- Executed the timed full-suite regression run (`.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest`) with Gradle's task-input cache active.
- Verified `:test`, `:integrationTest`, and `:e2eTest` were all `UP-TO-DATE` (`:test` and `:integrationTest` having already passed against identical inputs in post-refactor `verify`) with `rc=0` and `4.9` s wall-clock duration.
- Tallied existing XML counts across Unit (`50`), Integration (`69`), and E2E (`7`): `126` passed, `0` failed, `0` skipped.

## Files changed
- none

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest  →  BUILD SUCCESSFUL (rc=0, wall=4.9s; test, integrationTest, e2eTest UP-TO-DATE)
```

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit | 50 | 0 | 0 | 0.0 (`UP-TO-DATE`) |
| Integration | 69 | 0 | 0 | 0.0 (`UP-TO-DATE`) |
| E2E | 7 | 0 | 0 | 0.0 (`UP-TO-DATE`) |
| **Total (wall clock)** | **126** | **0** | **0** | **4.9** |

Slowest 3 classes:
- No test classes executed during this run (all three suite tasks were `UP-TO-DATE`). From the current XML results on disk: `shell.SmokeE2ETest` (7.2 s), `shell.ReplIT` (3.4 s), `shell.PathLookupIT` (0.9 s).

## Out of scope / follow-ups
- In `build.gradle.kts`, `e2eTest` declares `dependsOn(tasks.installDist)` and passes `-Dshell.installDir=...`, but unlike `integrationTest` (`inputs.files(mainRuntime)`), it does not register `installDir` as a task input (`inputs.dir(installDir)`). For M3-03 (`ShellState`/`Io`/`Command` unwired), E2E behavior is unchanged, but registering `installDir` as an input on `e2eTest` before `Main` rewiring (M3-08) would ensure cached regression runs re-execute `e2eTest` whenever the installed distribution changes.
