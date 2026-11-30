# M1-01 green tester 1
Per-change levels: unit `./gradlew test` (forced rerun) BUILD SUCCESSFUL, 1 test, 0 failures. integrationTest: not yet present (M1-02), not a failure.
- AC0 PASS: baseline-smoke.sh against absolute build/install/java-shell/bin/java-shell: 5/5 PASS (main-script, empty-line, cd-no-argument, type-no-argument, eof-without-exit), ALL PASS, rc 0.
- AC1 PASS: MainTokenizeSmokeTest.tokenize_splitsSimpleCommandIntoWords passes.
- AC2 PASS: installDist produces the start script; AC0 run used it.
- AC3 PASS: src/Main.java and src/Main.class absent; diff vs git HEAD:src/Main.java differs only on line 1 (package src; -> package shell;).
- AC4 PASS: check-ignore matches build/ and .gradle/ (ignored) and the negation rule !gradle/wrapper/gradle-wrapper.jar (not ignored); jar is untracked-but-not-ignored.
All M1-01 acceptance criteria met.
