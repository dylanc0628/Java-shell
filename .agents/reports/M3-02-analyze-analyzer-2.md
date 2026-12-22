# M3-02 analyze re-check (analyzer, re-check 2)

Subtask: M3-02 Extract `PathResolver`
Step: analyze
Level: unit
Kind: change
Verdict: **PASS** (0 blocking findings)

## Scope
Same as the previous M3-02 analyze run:
- `src/main/java/shell/PathResolver.java` (new; now with `toPath(File)` catching `InvalidPathException`)
- `src/main/java/shell/Main.java` (modified)
- `src/test/java/shell/PathResolverTest.java` (new; includes the unrepresentable-path test)
- `src/integrationTest/java/shell/PathLookupIT.java` (modified; includes the unrepresentable-name test)

## Tools and commands run
| Tool | Command | Result |
|---|---|---|
| Spotless (palantir-java-format) | `./gradlew --console=plain spotlessCheck` | pass, exit 0 |
| Checkstyle (main, test, integrationTest, e2eTest) | `./gradlew --console=plain spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest` | pass; `checkstyleMain` and `checkstyleE2eTest` were UP-TO-DATE in this run |
| Checkstyle, uncached | `./gradlew --console=plain --rerun-tasks checkstyleMain checkstyleTest checkstyleIntegrationTest` | BUILD SUCCESSFUL, exit 0 |
| Checkstyle XML error count | `grep -c '<error' build/reports/checkstyle/{main,test,integrationTest,e2eTest}.xml` | 0 in each of the four reports |
| javac `-Xlint:all -Werror` + Error Prone | `./gradlew --console=plain --rerun-tasks compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava` | BUILD SUCCESSFUL, exit 0 |
| Warning grep | `... --rerun-tasks compileJava compileTestJava compileIntegrationTestJava \| grep -i warning` | no output |
| Manual checks | TODO / `System.out` grep on the three new or changed files; import check on `PathResolver.java` | no TODOs, no `System.out`; imports `File`, `InvalidPathException`, `Path`, `Optional`, `Pattern` all used |

No tests were run (the analyzer does not run tests). No test task was invoked.

## Findings
| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| resolved | manual | `src/main/java/shell/PathResolver.java:35-40` | (earlier finding, from the previous run) | Earlier re-check items are resolved. The new `toPath` catch is narrow (`InvalidPathException` only) and introduces no lint or compile findings. | none |
| advisory (carried over) | manual (STYLE.md) | `src/main/java/shell/PathResolver.java` (constructor, `find`) | Javadoc tags | `@param`/`@return` are still missing on public members, which STYLE.md requires. This is the documentor's step. `-Xdoclint:all` has not been run on this subtask. | Documentor pass, or `./gradlew javadoc` |
| advisory (pre-existing) | Gradle `@SuppressWarnings` | `src/main/java/shell/Main.java:14` | DefaultCharset | `Scanner(System.in)` uses the platform charset. Pre-existing, pinned by its own TODO(M3). Not made worse. | Address in the subtask that owns `Main` input handling. |
| advisory (pre-existing) | manual (STYLE.md) | `src/main/java/shell/Main.java:9-11` | TODO comments | Stale TODOs remain from before this subtask. Not made worse. | Remove them in the subtask that closes each item. |
| advisory (pre-existing) | manual (STYLE.md) | `src/main/java/shell/Main.java` (builtins) | error output | Builtin errors still go to stdout, not stderr. Pre-existing per BASELINE.md. | Separate subtask. |
| advisory (out of scope) | Checkstyle / javac | `src/integrationTest/java/shell/MainProcessIT.java:27` | UnusedVariable | `@SuppressWarnings("UnusedVariable")` on an unchanged file. Not part of M3-02. | Leave for a later cleanup. |

False positives: none.

## Baseline comparison (BASELINE.md)
- Build warnings: 0 before, 0 now. Not worse.
- Static analysis: no new or worsened findings from the audit fix. The carried-over advisory is the documentor's Javadoc item.
- No blocking findings, so no re-check failures.

## Simplicity notes (Ponytail, review only, advisory)
Unchanged from the previous run. Not re-reviewed in depth, since the audit fix only adds a narrow `try`/`catch` around the path conversion. The `File` to `Path` round trip in `find` → `Main.findPath` is still a possible simplification (advisory only).

## Notes for the orchestrator
- Blocking findings from the previous run: none. Re-check of earlier items: all clear.
- The only item that touches this subtask's acceptance is the Javadoc `@param`/`@return` gap, which the documentor step should close.
