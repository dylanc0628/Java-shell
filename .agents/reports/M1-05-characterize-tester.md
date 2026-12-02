# M1-05 characterize - tester

## Existing suites (`./gradlew test integrationTest e2eTest installDist --rerun-tasks`)
BUILD SUCCESSFUL. test: 1 pass, integrationTest: 2 pass (2 classes x 1), e2eTest: 1 pass, 0 failures. `spotlessCheck` also passes.

## Smoke transcript vs baseline/M1-04
Matches exactly: main script exit 0 (hello world; `a  b c"d`; echo builtin; `ls is /usr/bin/ls`; `nosuchcmd: not found`; pwd project dir then /tmp; `cd: /nonexistent: No such file or directory`; `nosuchcmd: command not found`). Empty line: IndexOutOfBoundsException (Index 0, length 0), exit 1. `cd`/`type` no arg: IndexOutOfBoundsException (Index 1, length 1). EOF after `echo hi`: `hi` then NoSuchElementException "No line found". Suspected bugs unchanged, already tracked.

## Red state
- `./gradlew checkstyleMain` -> `Task 'checkstyleMain' not found in root project 'java-shell'.` (BUILD FAILED). Same expected for the other checkstyle tasks.
- `config/` directory does not exist (no checkstyle.xml).
- AC1-AC4 red for these reasons.

## Pristine Main.java
Copy: `.agents/reports/M1-05-Main.java.pre-lint`
sha256: 5b154139c32b998900ff0d693a9cb59ee4fe23b23222f878f965467d3e0eac80 (identical to current src/main/java/shell/Main.java).
Note: differs from M1-04 pre-lint copy (995d85d8...) because M1-04 green/refactor changed Main.java afterwards; this is the correct baseline for M1-05.

## Notes
No source/build/test files changed. No install requests (Checkstyle version install already in subtask).
