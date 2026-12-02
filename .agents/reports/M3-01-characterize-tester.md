# M3-01 characterize (tester)
Result: AC0 confirmed. No tests added; no gaps found.
- Tokenizer coverage: MainTokenizeTest = 30 parameterized cases (whitespace 5, single quotes 3, double quotes 7, backslash 5, adjacent parts 4, unterminated 2, operator chars 4) in 7 methods; MainTokenizeSmokeTest = 1 test. Total 31 tokenizer test cases (the "none dropped" count for AC1).
- Reviewed Main.tokenize branches (single, double with escape set, backslash, whitespace, trailing token): all covered by M2-01 cases.
- Per-change run (test + integrationTest, --rerun-tasks): BUILD SUCCESSFUL. Unit 31 tests, 0 failures. Integration 62 tests, 0 failures.
- Suspected bugs: none new.
