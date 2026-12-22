# M3-02 analyze (analyzer)

Subtask: M3-02 Extract `PathResolver`
Step: analyze
Level: unit
Kind: change
Verdict: **PASS** (0 blocking findings)

## Tools and commands run
| Tool | Command | Result |
|---|---|---|
| Spotless (palantir-java-format) | `./gradlew --console=plain spotlessCheck` | pass, exit 0 |
| Checkstyle (main, test, integrationTest) | `./gradlew --console=plain spotlessCheck checkstyleMain checkstyleTest checkstyleIntegrationTest` | pass; XML reports `build/reports/checkstyle/{main,test,integrationTest,e2eTest}.xml` contain 0 `<error>` entries |
| javac `-Xlint:all -Werror` + Error Prone | `./gradlew --console=plain --rerun-tasks compileJava compileTestJava compileIntegrationTestJava` | BUILD SUCCESSFUL, no warnings printed (fresh run, not up-to-date) |
| Manual checks | unused-import scan and TODO/`System.out` grep on the four files | no unused imports found; no new TODOs |

No tests were run (analyzer does not run tests). Gradle tasks were run with `--rerun-tasks` only on compile targets, so no test task ran.

## Scope
- `src/main/java/shell/PathResolver.java` (new)
- `src/main/java/shell/Main.java` (modified: `findPath` delegates to `PathResolver`)
- `src/test/java/shell/PathResolverTest.java` (new)
- `src/integrationTest/java/shell/PathLookupIT.java` (modified)

## Findings
| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| resolved | ErrorProne (StringSplitter) | `src/main/java/shell/Main.java` (old `findPath`) | StringSplitter | The `@SuppressWarnings("StringSplitter")` and the `String.split` call are gone; `PathResolver` uses `Pattern.splitAsStream`. No StringSplitter suppression remains in the changed files. | none |
| advisory (pre-existing) | Gradle `@SuppressWarnings` | `src/main/java/shell/Main.java:14` | DefaultCharset | `Scanner(System.in)` uses the platform charset. Pre-existing and pinned by its own TODO(M3). Not made worse. | Address in the subtask that owns `Main` input handling. |
| advisory (pre-existing) | manual (STYLE.md) | `src/main/java/shell/Main.java:9-11` | TODO comments | Stale TODOs ("Add testing", "Split Main") remain. The split TODO is done only in part. Pre-existing. | Remove the stale ones in the subtask that closes each item. |
| advisory (pre-existing) | manual (STYLE.md) | `src/main/java/shell/Main.java` (builtins) | error output | Builtin errors still go to stdout, not stderr. Pre-existing per BASELINE.md; STYLE.md says changing it needs its own acceptance criterion. | Separate subtask. |
| advisory (out of scope) | Checkstyle / javac | `src/integrationTest/java/shell/MainProcessIT.java:27` | UnusedVariable | `@SuppressWarnings("UnusedVariable")` on an unchanged file. Not part of M3-02. | Leave for a later cleanup. |

False positives: none reported.

## Baseline comparison (BASELINE.md)
- Build: 0 warnings before, 0 warnings now. Not worse.
- Static analysis: the baseline recorded 0 `javac` warnings. This subtask adds 0 new findings.
- No finding is new or made worse by this subtask, so no blocking findings.

## Simplicity notes (Ponytail, review only, advisory)
1. `PathResolver.find` converts `File` to absolute `Path` (`Path.of(file.getAbsolutePath())`), and `Main.findPath` then calls `.map(Object::toString)` to get a `String` back. The round trip is avoidable. Option: have `find` return `Optional<String>`, or use `file.toPath().toAbsolutePath()` and drop the `File` step. Advisory only, since `Optional<Path>` is a reasonable public type.
2. `Main.findPath` is a one-line wrapper around `new PathResolver(System.getenv("PATH")).find(command)`. Callers in `Main` could use `PathResolver` directly, but the wrapper keeps the `type` output unchanged, and the refactor tester tied AC5 to it. Keep unless the planner removes it.
3. The `pathValue == null || pathValue.isEmpty()` guard looks redundant but is not: `splitAsStream("")` yields one empty entry, and `null` would throw. Not flagged for removal. Validation of this kind is not a simplicity target.

## Checks against STYLE.md (advisory)
- Naming, one top-level type per file, camelCase methods, UPPER_SNAKE constant (`SEPARATOR`): conform.
- No `System.out` in `PathResolver`; no `System.exit` in library classes: conform.
- Imports: no wildcards; no unused imports in the four files.
- Javadoc on public type and method in `PathResolver` is present. `@param`/`@return` tags are not used, which STYLE.md requires on every public member. Advisory: `PathResolver` constructor and `find` lack `@param`/`@return` (documentor's domain, `Javadoc -Xdoclint:all` not yet run on this subtask). Severity: advisory.

## Notes for the orchestrator
- Javadoc (`-Xdoclint:all`) was not run; it belongs to the documentor step.
- Re-check mode is not needed: no earlier blocking findings existed for this step.
