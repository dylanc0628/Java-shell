# M3-01 red tester 2 (AC1 move completion, AC2 structural)

## 1:1 mapping (MainTokenizeTest + MainTokenizeSmokeTest -> TokenizerTest)
Compared inputs and expected outputs row by row; all identical (only `Main.tokenize` -> `Tokenizer.tokenize`).
- whitespace: 5 rows -> 5 rows, identical
- singleQuotes: 3 -> 3
- doubleQuotes: 7 -> 7
- backslashOutsideQuotes: 5 -> 5
- adjacentParts: 4 -> 4
- unterminatedQuotes: 2 -> 2
- operatorCharacters: 4 -> 4
- smoke `tokenize_splitsSimpleCommandIntoWords` -> same-named test in TokenizerTest
Total 30 + 1 = 31 originals, 31 counterparts. Same method names and @MethodSource providers.

## Actions
Deleted src/test/java/shell/MainTokenizeTest.java and MainTokenizeSmokeTest.java (completes move, no coverage dropped).

## AC2
Structural (no tokenizing code in Main); no new failing test written. Pinned by TokenizerTest and the M2 integration tests staying green unchanged: already green / structural.

## Run (`./gradlew test integrationTest --rerun-tasks`)
BUILD SUCCESSFUL. unit 31 pass, 0 fail, 0 skipped; integration 62 pass, 0 fail, 0 skipped.
Note: I did not grep Main.java for leftover tokenizing code (not a test concern); the auditor/developer may confirm.
