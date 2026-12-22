# Style Reference: <project>

Every agent follows this file. Where it's silent, follow the **base guide**. Where the two conflict, this file wins.
Tool configs must match this file; the developer keeps them in sync.

## Base guide
<e.g. Google Java Style / Palantir Java Format>

## Formatting
| Rule | Value |
|---|---|
| Indent | <4 spaces> |
| Line length | <120> |
| Braces | <K&R / attached, always required> |
| Trailing whitespace / final newline | <none / yes> |
| Enforced by | <Spotless + palantir-java-format> |

## Naming
| Kind | Convention | Example |
|---|---|---|
| Types (class/record/interface/enum) | <PascalCase> | `PathResolver` |
| Methods | <camelCase> | `resolvePath` |
| Variables / params | <camelCase> | `currentDir` |
| Fields | <camelCase> | `pathValue` |
| Constants | <UPPER_SNAKE> | `DEFAULT_TIMEOUT` |
| Enum values | <UPPER_SNAKE> | `STDOUT_APPEND` |
| Packages | <lowercase> | `shell.parse` |
| Type parameters | <single capital letter or PascalCase> | `T` |
| Files | <PascalCase.java matching top-level type> | `PathResolver.java` |

## Files & layout
- Directory layout: <`src/main/java/`, `src/test/java/`, `src/integrationTest/java/`, `src/e2eTest/java/`>
- Import order: <no wildcard imports; enforced by Spotless/Checkstyle>
- One top-level type per file: <yes>

## Language rules
- Standard: <Java 25 toolchain>; `-Xlint:all -Werror` + Error Prone
- Resource management: `try-with-resources` on every `AutoCloseable`
- Immutability: prefer `record` and unmodifiable collections where practical
- Nullability: prefer `Optional` returns over `null`
- File paths: prefer `java.nio.file.Path` over `java.io.File` in new code

## Error messages & logging
- <user errors on stderr, format conventions>

## Tests
- Framework: <JUnit 5 + AssertJ>
- Layout: `src/test/java/`, `src/integrationTest/java/`, `src/e2eTest/java/`
- File naming: <`*Test.java`, `*IT.java`, `*E2ETest.java`>
- Test naming: <`method_condition_result`>
- Structure: Arrange / Act / Assert; one behavior per test case
- Tags: <`@Tag("suspected-bug")` for characterization bug pins>

## Documentation
- Tool: <Javadoc>
- Comment style: <`/** ... */` with `@param`, `@return`, `@throws`>
- Required on: <all new or changed public types and members>
- Comments explain *why*, not *what*

## Commits
Subagents never touch git; the orchestrator commits each finished subtask after human approval and green regression, and never pushes.

## Approved: <date>
