# M1-05 green developer report (Attempt 1/3, after Approved install)

Approved install applied: `checkstyle = "14.5.0"` in the version catalog, with the core Gradle `checkstyle` plugin wired to it.

## Files changed
- `gradle/libs.versions.toml`: added `checkstyle = "14.5.0"` under `[versions]`. `toolVersion` reads it directly, so there is no `[libraries]` entry.
- `build.gradle.kts`: applied the `checkstyle` plugin and added `checkstyle { toolVersion = libs.versions.checkstyle.get(); maxWarnings = 0; isIgnoreFailures = false }`. The plugin creates a task for each of the four source sets, which gives `checkstyleMain`, `checkstyleTest`, `checkstyleIntegrationTest` and `checkstyleE2eTest`.
- `config/checkstyle/checkstyle.xml` (new):
  - Checks: `OneTopLevelClass`, `AvoidStarImport`, `NeedBraces`, `MultipleVariableDeclarations`, and the naming checks (package, type, method, local variable, parameter, lambda parameter, catch parameter, record component, member, type parameters, constant, static variable).
  - Suppression machinery: `SuppressWarningsHolder` (in `TreeWalker`) and `SuppressWarningsFilter` (in `Checker`).
  - It has no indentation, line-length or whitespace checks, so palantir formatting stays in charge of layout.
  - Method names: STYLE.md test names use underscores (`method_condition_result`). Two `MethodName` instances handle this. `MainMethodName` is strict camelCase and is suppressed under `src/(test|integrationTest|e2eTest)`. `TestMethodName` allows `camelCase(_segment)*` and is suppressed under `src/main`. Both suppressions use `SuppressionSingleFilter`.
- `src/main/java/shell/Main.java`: the only source edit. It adds a `// TODO(M3): braces and one declaration per statement land when tokenize moves into Tokenizer` comment and `@SuppressWarnings({"checkstyle:NeedBraces", "checkstyle:MultipleVariableDeclarations"})` on `tokenize`.

## Suppressions added
The expected findings in `tokenize` are the only ones. `Main.java` had the `MultipleVariableDeclarations` finding (line 113) and the `NeedBraces` findings in `tokenize` (lines 119-146). No other existing-code finding needed a suppression.

## Verification
`./gradlew spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest compileJava` gives BUILD SUCCESSFUL. I ran `spotlessApply` and it changed no files. I did not run any tests.

## Notes
- The first build failed for two reasons. I had put `OneTopLevelClass` under `Checker`, but it belongs in `TreeWalker`. The strict `MethodName` pattern also rejected the existing underscore test names. Both are fixed.
- For the tester, AC4: a wildcard import in a temporary file should now fail `AvoidStarImport`.
- For the orchestrator: add `checkstyleIntegrationTest checkstyleE2eTest` to the lint command in PROJECT.md line 94.
- Simplicity notes: none.
