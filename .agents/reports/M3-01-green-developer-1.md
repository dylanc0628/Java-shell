# M3-01 green developer 1 (Attempt 1/3)
- Added src/main/java/shell/parse/Tokenizer.java: final, private ctor, `public static List<String> tokenize(String)`; body moved unchanged from Main.
- Main.tokenize is now a one-line delegate to Tokenizer.tokenize (removed in AC2). Dropped the now-unused ArrayList import, added shell.parse.Tokenizer import.
- Checkstyle suppression: it is an annotation (@SuppressWarnings NeedBraces/MultipleVariableDeclarations) plus a TODO(M3) comment, which moved with the code to Tokenizer.tokenize. Main no longer has it. AC3 must remove it from Tokenizer and fix the code. config/checkstyle files untouched.
- Build: ./gradlew compileJava compileTestJava succeeds. Tests not run.
