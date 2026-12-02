# M2-E3 characterize (tester)

Level: e2e, Kind: backfill. Result: already green (expected). No source changes.

## Test added
`src/e2eTest/java/shell/ExternalCommandE2ETest.java`:
`externalCommand_afterCdWithQuotedArgs_getsSeparateArgsRealCwdAndTypeShowsAbsolutePath` (`@Timeout(60)`), via `InstalledShell`.
- AC1 covered. Helper `hello` (in temp bin dir, on PATH) prints `arg=[..]` per arg, `cwd=[$(pwd)]`, `env=[$PWD]`. Session: `cd sub`, `hello 'a b' c`, `type hello`, `exit`.
- Asserts: exit 0; a line ending `arg=[a b]`; a line `arg=[c]`; exactly 2 arg lines; `cwd=[<sub.toRealPath()>]`; a line ending `hello is <bin>/hello`.
- Child output goes straight to stdout (inherited I/O), so lines are checked, not the exact stream. The first arg line is prefixed by the prompt (`$ $ arg=[a b]`).

## $PWD observation (not asserted)
`$PWD` printed the `sub` dir as well. The test env is cleared (no PWD inherited), so `sh` computes PWD from its cwd. It says nothing about whether the shell updates PWD on `cd` (it doesn't). Not asserted.

## Proof it can fail (each reverted, no mutation left)
- `arg=[c]` -> `arg=[MUT]`: FAILED
- `cwd=[` + realSub -> `cwd=[x` + realSub: FAILED
- `"hello is "` -> `"hello was "`: FAILED

## Runs
- `./gradlew e2eTest --tests shell.ExternalCommandE2ETest`: passed (after fixing an Error Prone text-block warning, test-side only).
- `./gradlew test integrationTest e2eTest`: BUILD SUCCESSFUL.

## Suspected bugs
None.

## SUBTASKS.md
M2-E3 AC1 checked, status `characterized`.
