# baseline - tester report

## Build
- Command: `javac -Xlint:all -d <scratchpad>/baseline-out src/Main.java` (JDK openjdk 25.0.5)
- Result: success (exit 0), 0 warnings, 0 errors. Source: src/Main.java, 152 lines, `package src;`.
- No Gradle/gradlew, no build files.

## Tests
| Level | Count | Note |
|---|---|---|
| unit | 0 | no test sources or runner |
| integration | 0 | none |
| e2e | 0 | none |
Search for `*Test*.java`: none found. Nothing was created or installed.

## Smoke behavior (not a test suite; for later characterization)
Prompt "$ " is written to stdout with no newline. Errors that are handled go to stdout; stderr is empty in normal paths.
Main script (exit 0, stderr empty):
- `echo hello   world` -> `hello world`
- `echo 'a  b' "c\"d"` -> `a  b c"d`
- `type echo` -> `echo is a shell builtin`
- `type ls` -> `ls is /usr/bin/ls`
- `type nosuchcmd` -> `nosuchcmd: not found` (stdout)
- `pwd` -> project dir; `cd /tmp` prints nothing; `pwd` -> `/tmp`
- `cd /nonexistent` -> `cd: /nonexistent: No such file or directory` (stdout)
- `nosuchcmd` -> `nosuchcmd: command not found` (stdout)
- `exit` -> exits 0

Edge cases (all crash with a stack trace on stderr, exit 1, nothing extra on stdout):
- Empty line: IndexOutOfBoundsException, Index 0 out of bounds for length 0, at Main.java:25.
- `cd` with no argument: IndexOutOfBoundsException, Index 1 out of bounds for length 1, at Main.java:50.
- `type` with no argument: IndexOutOfBoundsException, Index 1 out of bounds for length 1, at Main.java:31.
- EOF without `exit` (`echo hi` only): output `hi`, then NoSuchElementException "No line found" from Scanner.nextLine at Main.java:22, exit 1.

## Suspected bugs (to pin as characterization: suspected bug)
1. Empty input line crashes the shell.
2. `cd` with no argument crashes.
3. `type` with no argument crashes.
4. EOF on stdin crashes with an exception instead of exiting.
5. Error messages go to stdout rather than stderr (design choice, confirm).

## Notes
- Stray src/Main.class left untouched.
- Install requests: none.
