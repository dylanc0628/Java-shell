# M3-02 fix tester 2 (auditor advisories N1-N3)

Test files only; no source changed.

## Changes
- N1: added `PathResolverTest.find_unrepresentableDirEntry_isSkippedAndLaterEntryIsFound`. PATH is `<tmp>/d\uD800:<tmp>/second`. The decoy is `<tmp>/d?/tool`, and the valid file is `<tmp>/second/tool`. A precondition asserts that `File(badDir,"tool").isFile()` is true. The test expects `find("tool")` to return the `second` file.
- N2: `find_candidateWithUnrepresentablePath_isNoMatchAndDoesNotThrow` now first asserts `new File(first, "t\uD800ol").isFile()` is true.
- N3: `PathLookupIT.lookup_nameUnrepresentableInPathEncoding_isNotFoundAndShellKeepsRunning` has `@EnabledOnOs(value = OS.LINUX, disabledReason = ...)`.

## Proof that N1 can fail
- I mutated the expectation to a wrong path (`expected.resolveSibling("zzz")`). The test failed, then I restored it.
- Reasoning, not run: against a stop-at-first-`File`-match version, the first candidate is `d?/tool`. It matches `File`, converting it to a `Path` fails, and the result is empty, so the `contains(expected)` assertion fails. The auditor's harness showed the same: mutant=empty. On the pre-fix code, `Path.of` throws `InvalidPathException`.

## Results (`./gradlew test integrationTest`)
- unit: 46 tests (was 45), 0 failures, 0 skipped
- integration: 68 tests, 0 failures, 0 skipped (the Linux gate keeps the N3 test running)
- BUILD SUCCESSFUL

No new suspected bugs. All three advisories are closed.
