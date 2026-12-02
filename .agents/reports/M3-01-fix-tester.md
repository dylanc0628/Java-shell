# M3-01 fix - tester

Rewrote `src/integrationTest/java/shell/SuiteWiringIT.java`: original method name `integrationSuite_canReferenceMainFromProductionCode`, body `assertThat(Main.class.getName()).isEqualTo("shell.Main")`. Dropped the `Tokenizer` and `List` imports. It no longer depends on `Main.tokenize` or `Main.findPath`.

Run: `./gradlew test integrationTest --rerun-tasks` gave BUILD SUCCESSFUL. Unit 31/0 failures, integration 62/0 failures.
