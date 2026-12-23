# M3-06 · regression · tester

**Result:** PASS

## Did
- Ran the full regression suite (`test`, `integrationTest`, `e2eTest`) via `.agents/plugins/tdd-workflow/scripts/gw.sh` with Gradle's task-input cache active.
- All three suites passed (`rc = 0`); `:test`, `:integrationTest`, and `:e2eTest` were `UP-TO-DATE` (existing XML pass counts carried forward, `0.0`s execution duration).
- Recorded per-level counts, durations, and wall-clock time (`5.0`s).

## Files changed
- none

## Commands
```
start=$(date +%s.%N); .agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest; rc=$?; end=$(date +%s.%N)  →  BUILD SUCCESSFUL (rc=0, wall=5.0s; test/integrationTest/e2eTest UP-TO-DATE)
```

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit (`UP-TO-DATE`) | 88 | 0 | 0 | 0.0 |
| Integration (`UP-TO-DATE`) | 69 | 0 | 0 | 0.0 |
| E2E (`UP-TO-DATE`) | 7 | 0 | 0 | 0.0 |
| **Total (wall clock)** | **164** | **0** | **0** | **5.0** |

Slowest 3 classes: none executed in this cached run (all 3 suites were `UP-TO-DATE`; from cached XMLs: `shell.SmokeE2ETest` 7.170s, `shell.ReplIT` 3.424s, `shell.PathLookupIT` 0.995s).

## Out of scope / follow-ups
- `:startScripts` and `:installDist` executed during this run, yet `:e2eTest` remained `UP-TO-DATE`; if `e2eTest` does not declare the `installDist` output directory as a Gradle task input, cached regression runs may skip E2E after `src/main` changes (M3 gate `--rerun-tasks` will still execute E2E).
