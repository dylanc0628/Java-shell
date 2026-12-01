# M1-04 characterize - tester

## Existing suites (`./gradlew test integrationTest e2eTest --rerun-tasks`)
BUILD SUCCESSFUL. test: 1 pass, integrationTest: 2 pass, e2eTest: 1 pass, 0 failures (same as M1-03).

## Smoke transcript vs baseline (`build/install/java-shell/bin/java-shell`)
Matches baseline / M1-03 exactly: main script exit 0, stderr empty (hello world; `a  b c"d`; echo builtin; `ls is /usr/bin/ls`; `nosuchcmd: not found`; pwd project dir then /tmp; `cd: /nonexistent: No such file or directory`; `nosuchcmd: command not found`). Empty line: IndexOutOfBoundsException (Index 0, length 0), exit 1. `cd`/`type` no arg: IndexOutOfBoundsException (Index 1, length 1), exit 1. EOF after `echo hi`: `hi` then NoSuchElementException "No line found", exit 1.
Suspected bugs: unchanged, already tracked.

## Red state
`./gradlew compileJava --rerun-tasks --info` filtered for errorprone/Xlint/Werror: no matches (only "Full recompilation is required" line). build.gradle.kts has no Error Prone plugin and no compilerArgs. AC1/AC3 red for that reason.

## Pristine Main.java
Copy: `.agents/reports/M1-04-Main.java.pre-lint`
sha256: 995d85d87e8d6579f1bec1b9cf407b7b4df35f245640b1344d7a4c38a0e71711 (identical to current src/main/java/shell/Main.java)

## Notes
No source/build/test files changed. No install requests.
