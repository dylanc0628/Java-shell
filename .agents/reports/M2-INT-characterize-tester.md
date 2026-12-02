# M2-INT characterize (tester)

Level: integration, Kind: backfill. Result: already green (expected). No source changes.

## AC1, AC2: tests added in `src/integrationTest/java/shell/HarnessIT.java` (all `@Timeout`, via `ShellProcess`)
- `harness_pathHomeAndCwd_areExactlyTheValuesTheTestSet` (AC1): helper `show` prints `PATH=[$PATH]`, `HOME=[$HOME]`, `PWD=[$(pwd -P)]`; stdout is exactly `$ PATH=[<bin>]\nHOME=[<home>]\nPWD=[<cwd real path>]\n$ `, stderr empty, exit 0.
- `harness_homeAbsent_isEmptyInChild` (AC1): no `HOME` in env -> `HOME=[]`.
- `harness_oneMibOnEachStream_isCapturedSeparatelyAndCompletely` (AC2): helper writes 16384 x 64-byte lines (1 MiB) to stdout and to stderr, interleaved. stdout is exactly `$ ` + 1 MiB + `$ `, stderr is exactly 1 MiB, exit 0, no hang (`@Timeout(120)`, harness timeout 20 s).

Proof each can fail (each mutated, run, reverted; file restored from backup and re-run green):
- `HOME=[]` -> `HOME=[x]`: `harness_homeAbsent...` FAILED
- `$ PATH=[` -> `$ PATH=[x`: `harness_pathHomeAndCwd...` FAILED
- `hasSize(ONE_MIB)` -> `hasSize(ONE_MIB + 1)`: `harness_oneMibOnEachStream...` FAILED
(An earlier combined sed mutation only applied one of the three; each was then redone and confirmed individually.)

## AC3: verified by search
Commands (run from repo root):
- `grep -rnE 'getenv\("(HOME|PATH)"\)|user\.home' src/integrationTest src/e2eTest` -> no output, exit 1 (no matches)
- `grep -rn "getenv" src/integrationTest src/e2eTest` -> no output, exit 1 (no `getenv` at all)
AC3 met.

## AC4
Pins carrying the `// characterization: suspected bug` comment all have `@Tag("suspected-bug")` (comment count = tag count per file):
- `ReplIT`: 4 (comment) / 4 (tag)
- `CdIT`: 3 / 3
- `PathLookupIT`: 3 / 3
- `BuiltinsIT`: 1 / 1
- e2eTest: none.
Total 11 / 11. `./gradlew test integrationTest --rerun`: BUILD SUCCESSFUL.

## Suspected bugs
None new.

## Install requests
None.

## SUBTASKS.md
Not edited by me; AC1-AC4 are all met, status can move to `characterized`.
