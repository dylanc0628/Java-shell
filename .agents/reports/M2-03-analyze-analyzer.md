# M2-03 analyze (analyzer)

**Verdict: PASS**

Scope: `src/integrationTest/java/shell/BuiltinsIT.java` (new in M2-03). No `src/main` changes in this subtask.

## Tools and commands run
Run with `--rerun-tasks` because the tester's run had left these tasks UP-TO-DATE, so the results would otherwise be cached:

```
./gradlew --console=plain --rerun-tasks spotlessCheck checkstyleIntegrationTest compileIntegrationTestJava
```

Result: BUILD SUCCESSFUL, exit 0. No test task was run (`check`, `test`, `integrationTest` were not invoked).

| Tool | What it covered | Result |
|---|---|---|
| Spotless + palantir-java-format (`spotlessCheck`) | Formatting of the new file | Pass, 0 violations |
| Checkstyle (`checkstyleIntegrationTest`, 14.5.0, `maxWarnings = 0`) | Style rules for the integration suite | Pass, 0 errors (`build/reports/checkstyle/integrationTest.xml` lists `BuiltinsIT.java` with no `<error>` entries) |
| `javac -Xlint:all -Werror` plus Error Prone (`compileIntegrationTestJava`) | Compiler warnings and bug patterns | Pass, 0 warnings, 0 Error Prone findings |

Manual checks (STYLE.md, tools not covering these):
- Lines over 120 columns: none.
- Trailing whitespace: none. Tabs: none. Final newline: present.
- Wildcard imports: none.
- Naming: test names follow `method_condition_expected` (e.g. `echo_quotedArguments_keepInnerSpacesAndEscapedQuote`). The class name `BuiltinsIT` follows the `<Feature>IT.java` convention.
- Comments explain why, not what (the `// characterization: suspected bug` note is a justified marker).

## Findings

| severity | tool | file:line | rule | message | suggested fix |
|---|---|---|---|---|---|
| (none) | | | | | |

No blocking findings. No advisory findings.

## Baseline comparison
- `.agents/BASELINE.md` has no Gradle static-analysis baseline (Spotless, Checkstyle, and Error Prone were added after adoption, so their baseline column is `n/a`). The file is new in this subtask, so there are no pre-existing findings to compare against, and nothing was made worse.

## Ponytail (review only)
- `BuiltinsIT.java`: nothing to flag. The file is tests (never minimized). Each test is one behavior, and the helper usage (`ShellProcess`, `@TempDir`, `BASIC_ENV`) is already shared.

## Install requests
None.

## Simplicity notes
None.
