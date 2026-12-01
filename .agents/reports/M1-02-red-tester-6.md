# M1-02 red tester 6 (AC6)

Level: integration (build/tooling). Result: **already green**.

Command: `./gradlew assemble testClasses integrationTestClasses e2eTestClasses --rerun-tasks --console=plain`
Exit 0, BUILD SUCCESSFUL, 8 actionable tasks, 8 executed.

Executed compile tasks: compileJava, compileTestJava, compileIntegrationTestJava, compileE2eTestJava
(plus classes, jar, startScripts, distTar, distZip, assemble, testClasses, integrationTestClasses, e2eTestClasses; resource tasks NO-SOURCE).
No `test`, `integrationTest`, or `e2eTest` task appeared in the task list.

Not done: breaking an expectation to prove the check can fail. It is an inspection of the task list, so a test task appearing would show the failure.
