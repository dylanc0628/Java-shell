# M3-02 fix tester 1 (developer attempt 1/3)

Result: PASS.

## Step 1: per-change levels after the fix
`./gradlew test integrationTest` passed.
`find_candidateWithUnrepresentablePath_isNoMatchAndDoesNotThrow` is now green.

## Step 2: integration pin added to PathLookupIT
`lookup_nameUnrepresentableInPathEncoding_isNotFoundAndShellKeepsRunning`
- Setup: env cleared, so the child runs in the C locale. PATH is a single dir holding an executable `t?ol`.
- Stdin: `type téol`, `téol`, `echo alive`, `exit`.
- Expected stdout: `$ t?ol: not found\n$ t?ol: command not found\n$ alive\n$ `. Stderr is empty and the exit code is 0.
- Observed output is identical to the draft in red-tester-5, so no difference to explain.
- Fail proof: I changed the expectation `alive` to `ALIVE`. The test FAILED. I then restored it, and it passes.
- I did not run it against the pre-fix source, because I may not edit source. red-tester-5 recorded the pre-fix behavior (InvalidPathException, shell exits 1).

## Final run
`./gradlew test integrationTest` passed.
- Unit: 45 tests, 0 failed, 0 skipped.
- Integration: 68 tests, 0 failed, 0 skipped.

Diagnosis: none needed.
