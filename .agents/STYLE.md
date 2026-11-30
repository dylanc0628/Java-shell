# Style Reference: Java-shell

Every agent follows this file. Where it's silent, follow the **base guide**. Where the two conflict, this file wins.
Tool configs (Spotless/palantir, Checkstyle) must match this file; the developer keeps them in sync.

## Base guide
Google Java Style Guide, **except for formatting**, which follows palantir-java-format (4-space indent, 120 columns). That matches the code as it existed at adoption.

## Formatting
| Rule | Value |
|---|---|
| Indent | 4 spaces, no tabs (existing code) |
| Line length | 120 (palantir default; the longest existing line is 112) |
| Braces | attached (K&R), always used, even for one-line bodies in new code |
| Trailing whitespace / final newline | none / yes |
| Enforced by | Spotless + palantir-java-format (`./gradlew spotlessCheck`); the first `spotlessApply` happens inside the Gradle subtask |

## Naming
| Kind | Convention | Example |
|---|---|---|
| Types (class/record/interface/enum) | PascalCase | `CdCommand` |
| Methods | camelCase, verb first | `findPath`, `tokenize` |
| Variables / params | camelCase | `currentDir` |
| Fields | camelCase, no prefix | `currentDir` |
| Constants (`static final`) | UPPER_SNAKE | `BUILTIN_NAMES` |
| Enum values | UPPER_SNAKE | `APPEND` |
| Packages | lowercase, root `shell` | `shell`, `shell.command` |
| Files | one top-level type per file, named after it | `Tokenizer.java` |

## Files & layout
- `src/main/java/shell/…`: application code, entry point `shell.Main`
- `src/test/java/shell/…`: unit tests; `src/integrationTest/java/shell/…`; `src/e2eTest/java/shell/…`
- Import order: as palantir/Spotless sorts it; no wildcard imports
- No compiled `.class` files in the source tree

## Language rules
- Java 25, no preview features
- Prefer `record`, sealed interfaces, and `switch` expressions/pattern matching (the existing code already uses arrow `switch`)
- Resources (`Process` streams, files, `Scanner`) in try-with-resources
- Prefer `java.nio.file.Path`/`Files` in new code. Existing `java.io.File` usage stays unless its subtask changes that code
- Never swallow `InterruptedException`: restore the interrupt flag (the existing code does this)
- Validate user input at the command boundary (missing arguments, empty lines) instead of letting `IndexOutOfBoundsException` escape
- No `System.exit` in library-style classes; only `Main` decides how the process ends
- Keep side effects (stdout/stderr, env, cwd) injectable so commands are unit-testable: pass `PrintStream`s and shell state in, don't call `System.out` directly from commands

## Error messages & logging
- Follow bash wording, which the existing code uses: `<cmd>: command not found`, `cd: <path>: No such file or directory`, `<name>: not found`
- Errors from builtins go to **stderr** (and to the `2>` redirection target once redirection exists). Existing code prints them to stdout; changing that is a behavior change and must be its own acceptance criterion
- No logging framework

## Tests
- Framework: JUnit 5 + AssertJ (`assertThat`)
- Layout: `src/test/java`, `src/integrationTest/java`, `src/e2eTest/java` (separate Gradle suites, so each level runs on its own)
- File naming: `<ClassUnderTest>Test.java`; integration `<Feature>IT.java`; E2E `<Scenario>E2ETest.java`
- Test naming: `methodOrBehavior_condition_expectedResult` in camelCase segments, e.g. `tokenize_singleQuotedSpaces_keepsOneToken`, plus `@DisplayName` when that helps
- Structure: Arrange / Act / Assert; one behavior per test
- `@ParameterizedTest` + `@CsvSource`/`@MethodSource` for tokenizer input tables; `@Nested` for grouping; `@TempDir` for files and directories
- No reliance on the developer's real `HOME`/`PATH`: inject the environment or use temp directories

## Documentation
- Tool: Javadoc with `-Xdoclint:all`, no warnings
- Required on every public type and member (`@param`, `@return`, `@throws`); `package-info.java` per package
- Comments explain *why*, not *what*

## Commits
Human-managed; agents don't commit.

## Approved: 2026-11-29
