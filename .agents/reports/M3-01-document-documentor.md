# M3-01 document documentor report

## Files changed
- `src/main/java/shell/parse/Tokenizer.java`: class Javadoc with the quoting and escaping rules as implemented, the unterminated-quote and operator behavior (pinned by `TokenizerTest`), and the utility-class note. `tokenize(String)` now has Javadoc with `@param`, `@return` (new, mutable, possibly empty list), `@throws NullPointerException`, plus thread-safety and complexity (O(n) time and space). Code unchanged.
- `src/main/java/shell/parse/package-info.java` (new): package comment for `shell.parse`, required by `.agents/STYLE.md` (one per package). No other package has one yet; this subtask only documents `shell.parse`.
- `CHANGELOG.md` (Unreleased, Changed): two entries. (1) Tokenizer extracted to `shell.parse.Tokenizer.tokenize(String)`, `Main.tokenize` delegate removed, behavior unchanged. (2) Tokenizer characterization tests moved from `MainTokenizeTest` and `MainTokenizeSmokeTest` to `src/test/java/shell/parse/TokenizerTest.java`.

No `docs/` directory exists, so no module page was updated. The subtask is a refactor, not a feature. `README.md` is not changed in this subtask.

## Verification
- Rule text was checked against the code in `Tokenizer.java` and against the `TokenizerTest` cases. The test rows in `TokenizerTest` match the rows in `MainTokenizeTest` at HEAD (compared by row text, identical).
- `./gradlew spotlessCheck checkstyleMain javadoc`: BUILD SUCCESSFUL. No tests run.
- Javadoc emits no warnings for `shell.parse` (`Tokenizer`, `package-info`).

## Discrepancy (not fixed, out of scope)
`./gradlew javadoc` reports 4 warnings in `src/main/java/shell/Main.java` (lines 13, 16, 95): no comment on `Main`, the default constructor, `main(String[])`, and `findPath(String)`. These are existing public symbols that this subtask did not change, so they are not documented here. They need a doc pass in the subtask that changes `Main` (or a backfill). The project's Javadoc gate (`-Xdoclint:all`, no warnings) is therefore not yet green for the whole project.

## Simplicity notes
None.
