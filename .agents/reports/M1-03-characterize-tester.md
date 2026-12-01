# M1-03 characterize - tester

## Existing suites (`./gradlew test integrationTest e2eTest --rerun-tasks`)
BUILD SUCCESSFUL. test: 1 pass, integrationTest: 2 pass, e2eTest: 1 pass, 0 failures.

## Smoke transcript vs baseline (`build/install/java-shell/bin/java-shell`)
Matches baseline-tester.md exactly.
- Main script: exit 0, stderr empty; outputs as baseline (hello world; `a  b c"d`; echo builtin; `ls is /usr/bin/ls`; `nosuchcmd: not found`; pwd = project dir then /tmp; `cd: /nonexistent: No such file or directory`; `nosuchcmd: command not found`).
- Empty line: IndexOutOfBoundsException (Index 0, length 0), exit 1.
- `cd`: IndexOutOfBoundsException (Index 1, length 1), exit 1.
- `type`: IndexOutOfBoundsException (Index 1, length 1), exit 1.
- EOF after `echo hi`: stdout `hi`, NoSuchElementException "No line found", exit 1.
Suspected bugs: unchanged from baseline (already tracked).

## Pristine Main.java
Copy: `.agents/reports/M1-03-Main.java.pre-format`
sha256: ed7d8b2de40140e6fd8c9c857fb7af7bda45e8c6fbf0495d069880adce8e829d

## Red state
- `./gradlew spotlessCheck` -> `Task 'spotlessCheck' not found in root project 'java-shell'.` (BUILD FAILED)
- `./gradlew spotlessApply` -> BUILD FAILED (same cause).
- AC1, AC2, AC4 are red for that reason; AC3 needs the pre-format copy above.

## Notes
No source/test files changed. No install requests (Spotless install is already listed in the subtask).
