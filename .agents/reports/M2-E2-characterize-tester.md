# M2-E2 characterize (tester)

Level: e2e, Kind: backfill. Result: already green (as expected). No source changes.

## Test added
`src/e2eTest/java/shell/NavigationE2ETest.java`:
`navigationSession_pwdCdTypeAndUnknownCommand_printsDirsLookupsAndExitsZero` (`@Timeout(60)`), run through `InstalledShell`.
- AC1 covered: session `pwd, cd sub, pwd, cd .., type echo, type nosuch, nosuch, exit` in a temp dir with `sub`.
- stdout is exactly `$ <work>\n$ $ <work/sub>\n$ $ echo is a shell builtin\n$ nosuch: not found\n$ nosuch: command not found\n$ `. Dirs use `toRealPath()`. Both not-found lines are on stdout, as today. Exit code is 0.
- stderr is not asserted: AC1 doesn't mention it. M4-03 updates the stream expectations.

## Proof it can fail
Changed `nosuch: not found` to `nosuch: MUTATED` in the expectation: `e2eTest` FAILED. Reverted (no `MUTATED` left).

## Runs
- `./gradlew e2eTest --tests shell.NavigationE2ETest`: passed.
- `./gradlew test integrationTest e2eTest`: BUILD SUCCESSFUL (no failures).

## Suspected bugs
None new. The existing "not found" messages on stdout are already known (M4-03).

## SUBTASKS.md
M2-E2 AC1 checked, status set to `characterized`.
