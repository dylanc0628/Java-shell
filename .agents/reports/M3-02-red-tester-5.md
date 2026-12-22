# M3-02 red tester 5

Level: unit. File: src/test/java/shell/PathResolverTest.java

## Red test (criterion: unrepresentable candidate path = no match, no throw; audit blocking finding, human-approved fix)
`find_candidateWithUnrepresentablePath_isNoMatchAndDoesNotThrow`: two PATH dirs each contain an executable `t?ol`; `find("t\uD800ol")` must be `Optional.empty()`.
Result: FAILS for the right reason:
`PathResolverTest > find_candidateWithUnrepresentablePath_isNoMatchAndDoesNotThrow() FAILED  java.nio.file.InvalidPathException at PathResolverTest.java:146`
Note: a later entry can't hold a valid match for the same name (the name itself is unrepresentable), so "search continues" is shown by both dirs matching via File yet the result ending empty without throwing.

## Coverage (not red)
`find_executableSymlink_returnsLinkPathNotTarget` (audit missing test 3, pins AC5 against toRealPath). Passes now. Fail proof: temporarily expected target.toRealPath() -> FAILED; restored.
Audit test 1's second half (normal `tool` still found in later dir) is already covered by existing tests (find_nonExecutableFileInEarlierDir..., find_commandInTwoPathDirs...), so no separate case added.

## Run
`./gradlew test --tests shell.PathResolverTest`: 14 tests, 1 failed (the red test), 13 pass.

## Integration pin (described, not added)
PathLookupIT (env cleared, ASCII path encoding): PATH dir with executable `t?ol` printing a marker; stdin `type téol\ntéol\necho alive\nexit\n`; expect `"$ t?ol: not found\n$ t?ol: command not found\n$ alive\n$ "`, exit 0, empty stderr, no marker. Today shell dies exit 1 after first prompt.

## Not done
Audit advisory tests 4-5 (PATH="" exec IT, /bin/sh precondition guards) not added; out of this step's scope.
