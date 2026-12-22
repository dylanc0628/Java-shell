# M3-02 · regression · tester

**Result:** PASS

## Did
- Executed the timed full-suite regression run (`./gradlew test integrationTest e2eTest --rerun-tasks`) across all test levels.
- Computed per-level pass/fail/skipped counts and XML durations from `build/test-results/{test,integrationTest,e2eTest}/*.xml`.
- Verified all 122 tests across Unit (46), Integration (69), and E2E (7) passed with 0 failures and 0 skipped.

## Files changed
- none

## Commands
```
./gradlew test integrationTest e2eTest --rerun-tasks  →  BUILD SUCCESSFUL (rc=0, wall=24.9s)
```

## Test timing
| Level | Passed | Failed | Skipped | Duration (s) |
|---|---|---|---|---|
| Unit | 46 | 0 | 0 | 0.1 |
| Integration | 69 | 0 | 0 | 6.0 |
| E2E | 7 | 0 | 0 | 7.3 |
| **Total (wall clock)** | **122** | **0** | **0** | **24.9** |

Slowest 3 classes:
1. `shell.SmokeE2ETest` (7.2 s)
2. `shell.ReplIT` (3.4 s)
3. `shell.PathLookupIT` (0.9 s)

## Assumptions
- Because `/home/dylanchilders/.gradle` is mounted read-only inside the command sandbox and background daemons do not persist across command invocations, Gradle ran with a writable scratch `GRADLE_USER_HOME` and `GRADLE_RO_DEP_CACHE=/home/dylanchilders/.gradle/caches`. Summed XML suite execution time is 13.5 s (vs. 13.4 s in M3-01); the 24.9 s wall-clock total includes ~5–6 s of cold Gradle daemon startup per isolated session (+29% vs. M3-01's 19.3 s warm-daemon run).
