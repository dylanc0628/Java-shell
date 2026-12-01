# M1-02 red tester-5 (AC5, integration level)

Command: `./gradlew check --dry-run`
Result: RED (not already green)

Output (trimmed):
:compileJava SKIPPED
:processResources SKIPPED
:classes SKIPPED
:compileTestJava SKIPPED
:processTestResources SKIPPED
:testClasses SKIPPED
:test SKIPPED
:check SKIPPED
BUILD SUCCESSFUL

Listed: `test`. Missing: `integrationTest`, `e2eTest` (not wired into `check`).
Developer action: register both Test tasks and make `check` depend on them (e.g. check.dependsOn(integrationTest, e2eTest)).
