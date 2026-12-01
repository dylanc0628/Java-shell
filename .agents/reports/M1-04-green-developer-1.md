# M1-04 green developer, attempt 1/3: BLOCKED on a test-source finding

Status: `compileJava` and `compileTestJava` pass. `compileIntegrationTestJava` FAILS. `compileE2eTestJava` was not reached (the task is skipped because of the integration failure, and `--continue` reported nothing for it). I did not run any tests.

## Changes
- `gradle/libs.versions.toml`: added the `errorprone` and `errorprone-plugin` versions, the `errorprone-core` library and the `errorprone` plugin, exactly as approved.
- `build.gradle.kts`: added `alias(libs.plugins.errorprone)`, `errorprone(libs.errorprone.core)`, and `tasks.withType<JavaCompile>().configureEach { options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror")) }`.
- No `--add-exports` or `--add-opens` flags were needed on JDK 25.
- `--info` shows `Resolved plugin [id: 'net.ltgt.errorprone', version: '5.2.0']`. Error Prone checks run: the findings below carry `[CheckName]` tags and errorprone.info links.

## Suppressions added in `src/main/java/shell/Main.java`
Each is a method-level `@SuppressWarnings` with a `// TODO(M3): <reason>` comment. There are no other edits to Main.java.
1. `main(String[])`: `@SuppressWarnings("DefaultCharset")`. `new Scanner(System.in)` uses the platform charset.
2. `findPath(String)`: `@SuppressWarnings("StringSplitter")`. `pathEnv.split(File.pathSeparator)`.

I used method scope because these findings are inside a try-with-resources header and a for-loop header, not a local variable declaration.

## Blocker: finding in a test source set (not mine to edit)
`src/integrationTest/java/shell/MainProcessIT.java:26`:
`warning: [UnusedVariable] The local variable 'err' is never read.`
(`CompletableFuture<String> err = drain(process.getErrorStream());`)
With `-Werror` this fails `compileIntegrationTestJava`.

Options for the orchestrator or tester:
- The tester removes or uses `err`, or adds `@SuppressWarnings("UnusedVariable")` on that variable. The variable may need to stay so stderr is drained. Using the call without assigning it, `drain(process.getErrorStream());`, would still drain it.
- The human or planner decides to disable `UnusedVariable` for test source sets in the build. I would not do this without sign-off.

After that is resolved, re-run the compile command. The e2eTest compile may report further findings.

## Simplicity notes
None.
