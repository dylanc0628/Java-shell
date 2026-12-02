# M2-01 characterize (tester)
- Added `src/test/java/shell/MainTokenizeTest.java`: 7 `@ParameterizedTest` methods (one per AC1-AC7), 30 cases, all pass against current code (already green).
- Build `./gradlew test spotlessCheck checkstyleMain checkstyleTest`: BUILD SUCCESSFUL (spotlessApply used on the test file only).
- Discrepancies from AC expectations: none. Suspected bugs: none. No source changes.

## Proof each method can fail (test-file mutation, then restored; green re-run confirmed)
| AC | method | case changed | observed failure |
|---|---|---|---|
| AC1 | whitespace... | [2] `  echo hi  ` expected hi -> hiX | FAILED [echo, hiX] |
| AC2 | singleQuotes... | [2] `'a\b'` expected a\b -> aXb | FAILED [aXb] |
| AC3 | doubleQuotes... | [7] `"a'b"` expected a'b -> aXb | FAILED [aXb] |
| AC4 | backslashOutsideQuotes... | [1] `a\ b` expected [a b] -> [a, b] | FAILED [a, b] |
| AC5 | adjacentParts... | [2] `a' 'b` expected [a b] -> [ab] | FAILED [ab] |
| AC6 | unterminatedQuotes... | [1] `'abc` expected abc -> abcX | FAILED [abcX] |
| AC7 | operatorCharacters... | [3] `a|b` expected [a|b] -> [a, b] | FAILED [a, b] |
Result: 7 of 31 executions failed, one per method. Values restored; suite green.
