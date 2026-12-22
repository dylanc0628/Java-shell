# M3-02 analyze re-check 3 (analyzer)

Subtask: M3-02 Extract `PathResolver`
Step: analyze
Level: unit
Kind: change
Verdict: **PASS** (0 blocking findings)

## Scope
Re-check after the human-requested rework:
- `src/main/java/shell/PathResolver.java` (new Javadoc and comments)
- `src/main/java/shell/Main.java` (`findPath` removed; `type` and the default branch call `PathResolver` directly)
- `src/test/java/shell/PathResolverTest.java` (`requireHostShell()` guards)
- `src/integrationTest/java/shell/PathLookupIT.java` (guards, new IT, Javadoc)
- Tool added this run: `javadoc` (`-Xdoclint:all` is the default in this JDK; warnings are reported)
- CHANGELOG.md checked for doc consistency only

## Tools and commands run
| Tool | Command | Result |
|---|---|---|
| Spotless (palantir-java-format) + Checkstyle (all four source sets) | `./gradlew --console=plain --rerun-tasks spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest checkstyleE2eTest` | BUILD SUCCESSFUL, exit 0 |
| Checkstyle XML error count | `grep -c '<error' build/reports/checkstyle/{main,test,integrationTest,e2eTest}.xml` | 0 in each of the four reports |
| javac `-Xlint:all -Werror` + Error Prone | `./gradlew --console=plain --rerun-tasks compileJava compileTestJava compileIntegrationTestJava compileE2eTestJava` | BUILD SUCCESSFUL, exit 0; no warning lines |
| Javadoc (`-Xdoclint`) | `./gradlew --console=plain --rerun-tasks javadoc` | BUILD SUCCESSFUL, exit 0; 3 warnings, all in `Main.java` (see below); 0 in `PathResolver.java` |
| Stale-reference grep | `grep -rn findPath src CHANGELOG.md README.md CLAUDE.md` | no references in `src`; 3 references in docs (see below) |

No tests were run (the analyzer does not run tests). No test task was invoked.

## Findings
| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| resolved | javadoc | `src/main/java/shell/PathResolver.java` | doclint `@param`/`@return` | The gap reported in re-check 2 is closed. `PathResolver` has no javadoc warnings now. | none |
| resolved | Main / grep | `src/main/java/shell/Main.java` | `findPath` removal | `findPath` is gone from `src`. Its `@SuppressWarnings("StringSplitter")` went with it. No dangling callers. | none |
| advisory (pre-existing) | javadoc | `src/main/java/shell/Main.java:13` | doclint: no comment | `public class Main` has no Javadoc. Lines are outside the diff, so this is not worse. | Add class Javadoc in the subtask that owns `Main` (M4 or the command-split subtask). |
| advisory (pre-existing) | javadoc | `src/main/java/shell/Main.java:13` | doclint: default constructor | Implicit constructor has no comment. Pre-existing. | Same as above. |
| advisory (pre-existing) | javadoc | `src/main/java/shell/Main.java:16` | doclint: no comment | `public static void main` has no Javadoc. Pre-existing. | Same as above. |
| advisory (doc, new) | manual | `README.md:148` | stale reference | Says the suppressions are `DefaultCharset` and `StringSplitter` in `shell.Main` (`main`, `findPath`). `findPath` no longer exists, so the `StringSplitter` suppression is gone too. | Documentor: update the README line. |
| advisory (historical, no action) | manual | `CHANGELOG.md:91,96` | references to `findPath` | These describe the change itself, so they are accurate history. | none |
| advisory (pre-existing) | Gradle `@SuppressWarnings` | `src/main/java/shell/Main.java:10` | DefaultCharset | `Scanner(System.in)` uses the platform charset. Pinned by its own TODO(M3). Unchanged by this subtask. | Address in the Main input-handling subtask. |
| advisory (pre-existing) | manual (STYLE.md) | `src/main/java/shell/Main.java:7-9` | TODO comments | Stale TODOs remain (`Redirection next`, `Add testing`, `Split Main`). Not made worse. | Remove each when its item closes. |

False positives: none.

Checks with no findings:
- Imports in `PathResolver.java` (`File`, `InvalidPathException`, `Path`, `Optional`, `Pattern`) are all used, and Checkstyle `UnusedImports` passes.
- `Main.java` still uses `java.io.File` (the `ProcessBuilder` directory), so its import is still needed.
- No TODO or `System.out` in `PathResolver.java`.

## Baseline comparison (BASELINE.md)
- Build warnings: 0 before, 0 now. Not worse.
- Static analysis: Checkstyle, Spotless, Error Prone and `-Xlint:all -Werror` are clean. Javadoc has 3 warnings, all pre-existing lines in `Main.java`. Not worse.
- No blocking findings.

## Simplicity notes (Ponytail, review only, advisory)
Did the rework go far enough? For `findPath` and the caller, yes. The wrapper and the `Optional`-to-`String`-to-null round trip are gone, and `type` consumes `Optional<Path>` directly. What remains:
- The `File` step in `find` is still justified. `Path.resolve` would turn an empty entry into a relative path and would drop the directory for an absolute name, and the pinned contract depends on both. The `toPath` helper is needed to catch `InvalidPathException`, since a lambda in the stream cannot hold a try/catch. The helper is the smallest form of that.
- `Pattern SEPARATOR` with `splitAsStream` replaces `String.split` to avoid a `StringSplitter` suppression. That is more machinery than one `@SuppressWarnings` line on `find`. Advisory: either form is acceptable; the project already accepts `@SuppressWarnings` for pinned behavior.
- `Main` builds `new PathResolver(System.getenv("PATH"))` at two call sites. Advisory only. The developer chose per-use construction on purpose so PATH is read at lookup time, as before.
- The `PathResolver` class Javadoc is about 30 lines and repeats the pinned contract that the tests also pin. STYLE.md requires this documentation, so it is not removable. Advisory: keep the Javadoc short and point to the tests for detail.
- `requireHostShell()` is duplicated in `PathResolverTest` and `PathLookupIT`. This is a test helper, so no removal is suggested. Advisory: move it to a shared test-support class if a third user appears.

## Notes for the orchestrator
- Blocking findings: none.
- The documentor should update `README.md:148` (stale `findPath` and `StringSplitter` reference).
- Main's class and `main` Javadoc warnings are pre-existing and belong to a later `Main` subtask.
