# M1-04 refactor (verify) - tester

Flags checked via a temporary init script (scratchpad, not in repo) printing `options.allCompilerArgs` in doFirst, with `--rerun-tasks`.

| Task | -Xlint:all | -Werror | -Xplugin:ErrorProne |
|---|---|---|---|
| compileJava | yes | yes | yes |
| compileTestJava | yes | yes | yes |
| compileIntegrationTestJava | yes | yes | yes |
| compileE2eTestJava | yes | yes | yes |

Tests: unit 1 passed (MainTokenizeSmokeTest; task UP-TO-DATE from earlier passing run, inputs unchanged), integration 2 passed (MainProcessIT, SuiteWiringIT; re-executed). 0 failures/skipped. BUILD SUCCESSFUL.

Result: gap closed; still green. All M1-04 criteria met.
