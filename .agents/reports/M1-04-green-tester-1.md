# M1-04 fix - tester (green-1)

## Suppression added (test code)
- src/integrationTest/java/shell/MainProcessIT.java: `@SuppressWarnings("UnusedVariable")` on local `err` plus a comment (stderr drained but unread, prevents child blocking on a full pipe). Drain kept, behavior unchanged. No other test-source findings; none in src/main.

## Build
`./gradlew compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava --rerun-tasks`: BUILD SUCCESSFUL.

## Tests (`test integrationTest e2eTest --rerun-tasks`): BUILD SUCCESSFUL
test 1 pass, integrationTest 2 pass (MainProcessIT, SuiteWiringIT), e2eTest 1 pass, 0 failures. Matches characterize report.

## AC results
- AC1 PASS: build.gradle.kts applies errorprone plugin 5.2.0 and `tasks.withType<JavaCompile>` adds `-Xlint:all -Werror`. Debug output of all four compile tasks shows `-Xplugin:ErrorProne` in all 4 and `-Xlint:all`/`-Werror` in compiler args (checked on compileJava; same withType config for all).
- AC2 PASS: diff vs M1-04-Main.java.pre-lint adds only two `// TODO(M3)` comments and two `@SuppressWarnings` ("DefaultCharset", "StringSplitter").
- AC3 PASS: temp test with `new IllegalStateException();` failed compileTestJava with `[DeadException] Exception created but not thrown`; file deleted, clean `--rerun-tasks` compileTestJava BUILD SUCCESSFUL.

All M1-04 acceptance criteria met. No install requests.
