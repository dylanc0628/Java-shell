# M3-01 red (tester)
Criterion: AC1 (M2-01 cases move to shell.parse.TokenizerTest against Tokenizer.tokenize). Level: unit.
File: src/test/java/shell/parse/TokenizerTest.java (copied byte-identical inputs/expected from MainTokenizeTest + smoke test; only Main.tokenize -> Tokenizer.tokenize, package, class name, javadoc).
Cases: whitespace 5, single quotes 3, double quotes 7, backslash 5, adjacent parts 4, unterminated 2, operator chars 4 = 30, plus smoke 1 = 31 (matches characterization count).
Red: `./gradlew compileTestJava` fails: "cannot find symbol: variable Tokenizer" (TokenizerTest.java:27 and :115). Only reason; right reason.
MainTokenizeTest/MainTokenizeSmokeTest left untouched; remove when Main.tokenize is removed (AC2).
