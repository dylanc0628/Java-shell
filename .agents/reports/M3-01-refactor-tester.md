# M3-01 refactor tester
Changed `src/integrationTest/java/shell/SuiteWiringIT.java`: now calls `shell.parse.Tokenizer.tokenize("echo hi")` (same assertion); method renamed `integrationSuite_canReferenceProductionCode`.
`./gradlew compileIntegrationTestJava` succeeds. `grep Main.tokenize src` returns no matches. Tests not run (per instruction).

## Test run
- `./gradlew test integrationTest --rerun-tasks`: BUILD SUCCESSFUL.
- Unit: 31 pass, 0 fail, 0 skipped. Integration: 62 pass, 0 fail, 0 skipped.
- AC2: `git diff` on `src/integrationTest` shows only `SuiteWiringIT.java` changed (M1-02 test); no M2 integration test touched. `Main.java` has no tokenizing code (only `import shell.parse.Tokenizer` and a `Tokenizer.tokenize` call; the remaining `@SuppressWarnings("StringSplitter")` is the PATH split, not tokenizing).
- AC3 is covered by the passing build (Error Prone/-Werror in compile).
- Result: PASS.
