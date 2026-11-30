# M1-01 characterize - tester report

## Result
AC0 pinning script written and passing against the current javac build (5/5 cases, "ALL PASS", exit 0).

## Script
- Location (test-owned): `/home/dylanchilders/src/Java-shell/src/test/smoke/baseline-smoke.sh` (outside `src/test/java`, so Gradle ignores it).
- Usage: `baseline-smoke.sh <launch command>`; the command is word-split, paths in it must be absolute (each case runs in a fresh mktemp cwd, removed on exit).
  - Now: `src/test/smoke/baseline-smoke.sh "java -cp <scratch>/cls src.Main"` (classes compiled with `javac -d <scratchpad>/cls src/Main.java`; nothing written into the repo).
  - For AC0 after the move: `src/test/smoke/baseline-smoke.sh /abs/path/build/install/java-shell/bin/java-shell`.
- Checks per case: stdout exact; stderr class (empty, or first line `Exception in thread "main" <type>: <message>` plus a `\tat ` stack frame; line numbers deliberately ignored); exit code. Exit 0 = all pinned, 1 = mismatch (prints want/got).
- Cases: main-script (exit 0, stderr empty, stdout incl. `$ ` prompts), empty-line, cd-no-argument, type-no-argument, eof-without-exit (the four crashes: exit 1, IndexOutOfBounds 0/1/1, NoSuchElementException "No line found").
- Environment-dependent expectations are computed: `pwd` expects the temp cwd (`pwd -P`), `type ls` expects `command -v ls`.

## Proof each check can fail
Mutated copies / wrapper launchers (scratch only), each produced FAIL and exit 1:
- stdout: changed expected text to `hello worldX` -> FAIL main-script: stdout.
- exit code: expected 0 for empty-line -> FAIL exit(1!=0).
- exception type: expected IllegalStateException -> FAIL stderr-class.
- exception message: expected `Index 9` -> FAIL stderr-class.
- stderr empty: main-script fed `cd` (crash) -> FAIL stdout, exit, stderr(not empty).
- Wrapper adding `echo oops >&2` -> FAIL stderr(not empty); wrapper forcing exit 0 -> FAIL exit(0!=1) on the 4 crash cases; nonexistent launcher -> all fail.
(One bug in my own script, unbound variable under `set -u`, was found by this exercise and fixed; final script re-run green.)

## Observations
- Crash cases also leave the `$ ` prompt on stdout (consistent with baseline "nothing extra"); pinned as `$ `.
- Suspected bugs pinned as-is (all four crash cases, plus error messages going to stdout): empty line, `cd`/`type` with no argument, EOF without `exit`. Not fixed.
- Stray `src/Main.class` left untouched; no build system created; no install requests.
