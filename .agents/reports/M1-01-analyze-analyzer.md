# M1-01 analyze — analyzer

_Saved by the orchestrator from the analyzer's hand-back (the agent could not write the report file)._

**Verdict: PASS** (0 blocking findings)

## Commands (JDK 25.0.5)
- `javac -Xlint:all -Werror` on src/main/java/shell/Main.java → rc 0
- `javac -Xlint:all -Werror` on MainTokenizeSmokeTest (JUnit/AssertJ jars from Gradle cache) → rc 0
- `bash -n src/test/smoke/baseline-smoke.sh` → rc 0
- Hygiene greps; `git show HEAD:src/Main.java | diff` → only the package line differs.
- Not run: shellcheck (not installed), Spotless/Error Prone/Checkstyle (M1-03..05), doclint (later).

## Findings (all advisory)
| severity | file:line | message |
|---|---|---|
| pre-existing | Main.java:24,37,59,143 | trailing whitespace (Spotless will fix in M1-03) |
| pre-existing | Main.java:13,14,91,106 | no Javadoc on public members |
| advisory (ponytail) | build.gradle.kts:20-22 | `applicationName = "java-shell"` equals the default from rootProject.name |
| pre-existing (ponytail) | Main.java:22-23 | commented-out `System.err.println(arguments)` |
| pre-existing | Main.java:25-86 | baseline crashes (empty line, cd/type no arg, EOF) still present; pinned, not worsened |

## Optional install request (not approved, not run)
- shellcheck (dev tool), `sudo dnf install ShellCheck`, to lint baseline-smoke.sh. Non-blocking.

## Simplicity notes
- `applicationName` duplicates the default.
