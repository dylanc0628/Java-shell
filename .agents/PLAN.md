# Plan: Java-shell

Mode D (inventory). The project is adopted: one source file, `src/Main.java` (`package src;`, 152 lines), no build system, no tests. This plan records the current state and plans only the remaining work from `PROJECT.md`.

## Existing modules (adopted projects)
Everything lives in `src/Main.java`, so the "modules" below are the logical parts of that file. All of them are moved or rewritten by later milestones.

| Module | Responsibility | Test status (tested / partial / untested) | Known issues | Backfill? |
|---|---|---|---|---|
| REPL loop (`Main.main`, lines 14-89) | Prints the `$ ` prompt (no newline), reads a line with `Scanner`, tokenizes it, dispatches on `arguments.get(0)`, loops until `exit` | untested | Empty or blank line crashes (`IndexOutOfBoundsException`, line 25). EOF crashes (`NoSuchElementException`, line 22). Commented-out debug line (23). Trailing whitespace. | **yes**: M3 rewrites it into `Shell`; prompt format, loop and exit status must be pinned first |
| Tokenizer (`Main.tokenize`, lines 106-151) | Splits a line into words: whitespace, single quotes, double quotes (backslash escapes only for `" \ $ \``), backslash escapes outside quotes, adjacent quoted parts join one word | untested | Brace-less `if`/`else`; three booleans declared on one line. Unterminated quotes are silently accepted (current behavior, to be pinned, not changed). | **yes**: pure function, easy to pin with a table, and M5 changes it to recognize operators. Highest value per test. |
| PATH lookup (`Main.findPath`, lines 91-104) | Returns the absolute path of the first executable regular file named `command` in `PATH`, or `null` | untested | Reads `System.getenv("PATH")` directly, so it can't be unit-tested without a subprocess. An empty `PATH` entry resolves against the JVM's cwd (not the shell's `cd` dir). `null` return instead of `Optional`. | **yes**: used by both `type` and external execution, and moved in M3 |
| Builtins (`exit`, `echo`, `type`, `pwd`, `cd`; `switch` cases, lines 26-68) | `exit` stops the loop (status 0); `echo` joins args with one space; `type` reports builtin / path / not found; `pwd` prints the shell's current dir; `cd` handles absolute, relative, `~`, `~/…`, canonicalizes | untested | `cd` / `type` with no argument crash. `cd ~` with `HOME` unset throws `NullPointerException`. Errors go to stdout. Builtin names are listed twice (the `type` if-chain and the `switch`). `cd` I/O error prints the misleading `<arg> failed to execute`. | **yes**: every builtin is moved in M3 and several change in M4 |
| External execution (`default` case, lines 69-85) | Looks the command up with `findPath`, runs it with `ProcessBuilder` in the shell's current dir, `inheritIO()`, waits for it | untested | Exit code is ignored. `failed to execute` / `command not found` go to stdout. Interrupt flag is restored correctly. | **yes**: moved in M3, extended in M5 (redirection) and M6 (pipelines) |
| Build / layout | none: `javac` by hand | n/a | No build tool. `package src;`. Stray `src/Main.class` in the source tree. `.gitignore` ignores `*.jar`, which would also hide `gradle/wrapper/gradle-wrapper.jar`. | n/a (M1 replaces it) |

**Backfill (approved 2026-11-29):** all five code modules: tokenizer, PATH lookup, builtins, external execution, REPL loop. Reason: there is only one file and M3 moves every line of it, so any part left unpinned would be refactored without a safety net.

## Pre-existing failures (from BASELINE.md)
There are no tests, so there are no failing tests. The baseline smoke run found these defects. Each is pinned as `characterization: suspected bug` in M2 and fixed in M4 (`Kind: change`).

| Test | Cause | Proposal (fix subtask / leave) |
|---|---|---|
| Empty or blank line crashes (exit 1, stack trace) | `arguments.get(0)` on an empty list | fix in M4 (robustness) |
| `cd` with no argument crashes | `arguments.get(1)` | fix in M4 |
| `type` with no argument crashes | `arguments.get(1)` | fix in M4 |
| EOF without `exit` crashes | `Scanner.nextLine()` with no `hasNextLine()` check | fix in M4 |
| `cd ~` / `cd ~/x` with `HOME` unset: `NullPointerException` | `System.getenv("HOME")` is null | fix in M4: `cd: HOME not set` on stderr, dir unchanged (decision 4) |
| Builtin and shell errors go to stdout | design at adoption; STYLE wants stderr | fix in M4 as its own acceptance criterion (approved behavior change, decision 4) |
| External command exit code ignored | `waitFor()` result discarded | leave: there is no `$?` or `&&`, so nothing consumes it (decision 7) |
| Command names containing `/` (`/bin/sh`, `./x`, `sub/x`) never run and `type` says `not found` | `findPath` joins the name to every `PATH` dir (`new File(dir, "/bin/sh")`) | fix in M4 (M4-06, decision 9); pinned as `suspected bug` in M2-05 |
| Stray `src/Main.class` | old manual compile | delete in M1 (approved) |

## Goals
- A Gradle build (wrapper 9.8.0, Kotlin DSL, `application`, Java 25 toolchain) with three test suites, lint, and formatting, and the code in package `shell` under `src/main/java/shell/`, with no behavior change.
- Characterization tests that pin today's behavior before any existing code is changed.
- A clean structure: small classes behind a `Command` interface, with injectable streams, environment and cwd.
- No crashes on empty/blank input, missing `cd`/`type` arguments, EOF, or unset `HOME`; errors on stderr.
- Command names containing `/` (absolute, or relative to the shell's current dir) run directly, and `type` reports them as bash does (decision 9).
- Output redirection: `>`, `1>`, `>>`, `1>>`, `2>`, `2>>`, for builtins and external commands.
- Pipelines `cmd1 | cmd2 | …`, with builtins allowed in any position.

## Non-goals
- Windows support (PATHEXT, drive letters, Windows quoting)
- Command history, tab completion, line editing (need raw terminal mode)
- A database or any persistence
- Variables and expansion (`$X`, `$?`), globbing, job control, `&&`/`||`/`;`, scripting constructs, input redirection (`<`), here-docs, fd duplication (`2>&1`; it is rejected with a clear error on stderr and nothing runs, decision 10)
- `~` expansion anywhere except `cd` (as today)
- Exit status tracking (`exit N`, `$?`): confirmed non-goal (decision 7)

## Architecture
A single-module CLI (`application` plugin, main class `shell.Main`), JDK only. `Main` wires the real process (stdin, stdout, stderr, environment, `user.dir`) into a `Shell` and turns its result into the process exit status. Everything below `Main` takes its streams, environment and cwd as arguments, so it can be tested in-process.

```
Main ──► Shell (REPL: prompt, read line, EOF)
            │
            ├─► Tokenizer ──► Parser ──► Pipeline(SimpleCommand(args, redirections)…)      [Parser: M3, redirections M5, pipes M6]
            │
            └─► Executor ──► Builtins registry ──► Command impls (exit, echo, type, pwd, cd)
                    │                                  │
                    │                                  └─► ShellState (cwd, env, exit flag), PathResolver
                    └─► external: ProcessBuilder (Redirect.INHERIT / to / appendTo / PIPE)
```

Design choices that matter for later milestones:
- **External commands keep `inheritIO` by default** (M3). That keeps interactive programs (`vim`, `less`) attached to the terminal. Redirection (M5) uses `ProcessBuilder.Redirect.to/appendTo`, so the JDK does the file I/O and no copy threads are needed for a single command.
- **Builtins write to `PrintStream`s** they are given. With redirection, the executor opens the target file and passes a `PrintStream` on it (closed in try-with-resources).
- **Pipelines (M6):** consecutive external commands are started with `ProcessBuilder.startPipeline` (JDK 9+), which connects them with OS pipes. A builtin's output is fed into the next process's stdin by one pump thread (virtual thread) so a large output can't deadlock the shell. No builtin reads stdin, so a process piping into a builtin gets a pipe (`Redirect.PIPE`) for its stdout, and the shell closes that pipe's read end when the builtin finishes; the producer then gets SIGPIPE / EOF as in bash, so `yes | echo x` ends (decision 8; replaces the earlier `Redirect.DISCARD` idea, which would hang on an endless producer). Every process is waited for; on failure the started ones are destroyed.
- **Operators are recognized by the tokenizer** (M5), not by string matching on words, so `echo '>' x` still prints `> x`.

### Modules
Package `shell` unless noted. Exact class split is finalized in the subtasks.

| Module | Responsibility | Depends on |
|---|---|---|
| `Main` | Entry point: builds `Shell` from `System.in/out/err`, `System.getenv()`, `user.dir`; maps the result to the process exit status. Only place that may end the process. | `Shell` |
| `Shell` | REPL: prompt `$ `, read a line, stop on EOF or `exit`, skip blank lines, hand the line to the parser and executor | `Tokenizer`, `Parser`, `Executor`, `ShellState` |
| `ShellState` | Mutable shell state: current dir (`Path`), environment map, exit-requested flag | none |
| `Tokenizer` (`shell.parse`) | Line → words (M3); words + operator tokens `>`, `1>`, `>>`, `1>>`, `2>`, `2>>`, `|` (M5/M6) | none |
| `Parser` (`shell.parse`, M3; redirections M5, pipes M6) | Words (M3) / tokens (M5+) → `Pipeline` of `SimpleCommand(args, redirections)`; syntax errors for a missing target or an empty pipeline segment | `Tokenizer` tokens |
| `PathResolver` | Find an executable on a given `PATH` string; replaces `findPath` | none |
| `Command` + builtins (`shell.command`) | `Command` interface; `ExitCommand`, `EchoCommand`, `TypeCommand`, `PwdCommand`, `CdCommand` | `ShellState`, `PathResolver` |
| `Builtins` (`shell.command`) | Registry: name → `Command`; the single `BUILTIN_NAMES` source used by both dispatch and `type` | builtins |
| `Executor` (`shell.exec`) | Runs a `SimpleCommand` (M3), applies redirections (M5), runs a `Pipeline` (M6); builtins in-process, externals via `ProcessBuilder` | `Builtins`, `PathResolver`, `ShellState` |
| Build (`build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `config/checkstyle/checkstyle.xml`) | Compile, three test suites, lint, format, `installDist` | none |

### Key interfaces / data models
Indicative signatures; names and details are settled in the subtasks.

```java
// M3
public final class ShellState {
    ShellState(Path currentDir, Map<String, String> env);
    Path currentDir();
    void changeDir(Path canonicalDir);
    Optional<String> env(String name);          // PATH, HOME
    boolean exitRequested();
    void requestExit();
}

public record Io(InputStream in, PrintStream out, PrintStream err) {}

@FunctionalInterface
public interface Command {
    /** Runs the builtin; reports user errors on io.err(), never throws for bad input. */
    void run(List<String> args, ShellState state, Io io);
}

public final class Builtins {
    public static final Set<String> BUILTIN_NAMES;   // exit, echo, type, pwd, cd
    Optional<Command> lookup(String name);
}

public final class PathResolver {
    PathResolver(String pathEnv);                    // value of PATH, may be null
    Optional<Path> find(String command);
}

public final class Tokenizer {
    static List<String> tokenize(String line);       // M3: same behavior as Main.tokenize
}

// M5 / M6
public sealed interface Token permits Token.Word, Token.Op, Token.FdDup {
    record Word(String text) implements Token {}
    record Op(Operator op) implements Token {}
    record FdDup(String text) implements Token {}  // "2>&1" etc.; the parser always rejects it (decision 10)
}
public enum Operator { PIPE, STDOUT, STDOUT_APPEND, STDERR, STDERR_APPEND }   // "1>" == STDOUT, "1>>" == STDOUT_APPEND

public record Redirection(int fd, String target, boolean append) {}          // target resolved against ShellState.currentDir()
public record SimpleCommand(List<String> args, List<Redirection> redirections) {}
public record Pipeline(List<SimpleCommand> commands) {}                       // size 1 == plain command

public final class Parser {
    static Pipeline parse(List<Token> tokens) throws SyntaxException;
}

public final class Executor {
    void execute(Pipeline pipeline, ShellState state, Io io);
}
```

## Milestones
1. **M1 Build and layout:** `./gradlew` builds the shell; code is `shell.Main` in `src/main/java/shell/`; `src/Main.class` is gone; `test`, `integrationTest`, `e2eTest` suites exist and `check` depends on all three; `e2eTest` runs after `installDist` and gets the install dir; Spotless (palantir), Error Prone, Checkstyle, `-Xlint:all -Werror` are wired; `.gitignore` covers `build/`, `.gradle/` and un-ignores `gradle/wrapper/gradle-wrapper.jar`. **Behavior is unchanged** (only `spotlessApply` formatting and the package line differ). Kind: change.
   - **Install requests are made at the time of this milestone**, one per item, in order: the Gradle wrapper (generated with the installed system Gradle 9.8.0), then JUnit 5 + AssertJ, then Spotless + palantir-java-format, then Error Prone (plugin + core), then the Checkstyle tool version. See `Proposed dependencies`.
   - AC0 for this milestone can't use automated tests (none can run before Gradle exists). Decided (decision 1): AC0 is met by re-running the baseline smoke transcript (`.agents/reports/baseline-tester.md`) against `installDist` after the move, plus the E1 smoke test.
   - Lint findings on existing code (decision 2): narrow `@SuppressWarnings("<Check>")` with a reason comment in M1, real fix in M3 under the M2 tests.
2. **M2 Backfill (characterization):** tests pin the behavior listed in `Existing modules`, including the crashes as `suspected bug`. No source changes. Kind: backfill.
   - Tokenizer: unit tests calling `shell.Main.tokenize` directly (table-driven).
   - REPL, builtins, `findPath`, external execution: **integration** tests that start the shell as a subprocess (`java -cp <main classes> shell.Main`) with a controlled environment (`PATH` pointing at `@TempDir` scripts, `HOME` set or removed) and cwd. They go in `integrationTest` so they run **per change** during M3/M4 (E2E only runs at the gate). Decided (decision 3).
   - E2E scenarios E2 and E3 through the installed start script.
3. **M3 Structure:** `Main` is split into the modules above behind the `Command` interface, with injected streams/env/cwd. Behavior is identical: every M2 test still passes unchanged except where a test referenced `Main.tokenize`/`Main.findPath` directly (those move to `Tokenizer`/`PathResolver` with the same cases). New unit tests cover each class in-process. Kind: change.
4. **M4 Robustness and stderr:** blank lines re-prompt; `cd` and `type` with no argument don't crash; EOF ends the shell with status 0; `HOME` unset gives a message instead of an NPE; all builtin and shell error messages go to stderr (approved behavior change, its own acceptance criterion). The M2 `suspected bug` tests are updated to the new behavior in the same subtasks. Kind: change. Semantics (decision 4, bash):
   - `cd` with no argument goes to `HOME`.
   - `cd`, `cd ~`, `cd ~/x` with `HOME` unset: `cd: HOME not set` on stderr, current dir unchanged.
   - `type` with no argument prints nothing.
   - EOF ends the shell with status 0 and prints nothing more.
   - `<cmd>: command not found` also goes to stderr. Existing wording is kept (`nosuch: not found`, etc.); only the stream changes.
   - Command names containing `/` (decision 9, bash): an absolute name, or a relative one resolved against the shell's current dir, runs directly when it is an executable regular file; `PATH` isn't searched. Otherwise the error goes to stderr: `<cmd>: No such file or directory` (missing), `<cmd>: Permission denied` (not executable), `<cmd>: Is a directory`. `type <name-with-/>` prints `<name> is <name>` for an executable file, else `<name>: not found` on stderr. Kind: change (M4-06), AC0 = the M2-05 suspected-bug pins.
5. **M5 Redirection:** the tokenizer emits operator tokens; the parser builds `SimpleCommand(args, redirections)`; `>`/`1>` truncate, `>>`/`1>>` append, `2>`/`2>>` capture stderr; works for builtins and external commands; targets resolve against the shell's current dir; missing target is a syntax error; an unopenable target prints an error and the command doesn't run. Kind: change (tokenizer, parser, executor). Risk: high. Details (decision 5, bash):
   - Glued operators are supported: `echo a>f`, `echo a 2>f`.
   - Repeated redirections of the same stream: every target is created/truncated in order, the last one wins.
   - Missing parent dir: `<target>: No such file or directory` on stderr, and the command doesn't run.
   - fd duplication (`N>&M`, `N>>&M`, `>&M`, also `2> &1`) is a syntax error (decision 10): `syntax error: fd duplication (2>&1) is not supported` on stderr, nothing runs, and no file (named `&1` or otherwise) is created. fd duplication itself stays a non-goal.
   - Other bash-style details accepted at SUBTASKS approval (decision 10): missing target → `syntax error near unexpected token 'newline'` / `'<op>'`; open failures → `<target>: Is a directory` / `Permission denied`; open-failure messages always go to the shell's stderr; redirections are applied before command lookup; `3>f` treats `3` as a word.
6. **M6 Pipelines:** `|` splits a line into a pipeline; external-only pipelines use `startPipeline`; builtins work at the start, middle and end; per-segment redirections apply; empty segments are syntax errors; the shell waits for every process and leaks no processes, threads or file handles. Kind: change (tokenizer, parser, executor) + new. Risk: high. Details (decision 6):
   - Builtins are allowed in any position; builtin output is fed to the next process by a virtual-thread pump.
   - `cd`/`exit` inside a pipeline have no effect on the shell (bash subshell semantics).
   - Redirections inside segments are allowed (`ls 2> e.txt | wc -l`).
   - Empty segments (`| wc`, `ls |`, `ls | | wc`) give bash's wording: `syntax error near unexpected token '|'`.

## Integration points
| Milestone | Modules | Contract to verify |
|---|---|---|
| M1 | Gradle build, main source set, three test suites, `installDist` | Each suite compiles and runs its own tests in isolation; `e2eTest` depends on `installDist` and receives the install dir (system property); `check` depends on all three; lint tasks run without running tests |
| M2 | Test harness (subprocess launcher), existing `shell.Main` | The harness controls `PATH`, `HOME` and cwd of the shell process and captures stdout, stderr, exit code; no test reads the developer's real `HOME`/`PATH` |
| M3 | `Main`, `Shell`, `Tokenizer`, `Builtins`, `Command` impls, `ShellState`, `PathResolver`, `Executor` | `type` and dispatch use the same `BUILTIN_NAMES`; `cd` updates the `ShellState` read by `pwd` and used as the working dir of external commands; `PathResolver` gets `PATH` from `ShellState`, not `System.getenv`; `exit` ends the loop with status 0; M2 subprocess tests pass unchanged |
| M4 | `Shell`, `Main`, `CdCommand`, `TypeCommand`, `Executor`, `PathResolver`, `Io` | Error text goes to `io.err()` and nothing to `io.out()` for error paths; EOF from the input stream ends `Shell` normally and `Main` exits 0; blank lines don't reach the executor; for a name with `/`, `type` and execution agree and both resolve against `ShellState.currentDir()` (not the JVM cwd, not `PATH`) |
| M5 | `Tokenizer` (operator tokens), `Parser`, `Executor`, builtins, `ProcessBuilder` redirects, `ShellState` | Quoted or escaped `>` stays a word; fd duplication (`2>&1`) is rejected before anything runs or any file is opened; redirections are removed from the args; builtins write to the opened file, externals get `Redirect.to/appendTo`; relative targets resolve against `ShellState.currentDir()` (not the JVM cwd); files are closed after each command; `2>` captures builtin errors too |
| M6 | `Tokenizer` (`|`), `Parser`, `Executor`, builtins, `ProcessBuilder.startPipeline`, redirection | Stdout of segment n reaches stdin of segment n+1; builtin output pumped without deadlock; process → builtin gets a pipe whose read end is closed when the builtin finishes (the producer ends, its output is shown nowhere); a segment's own redirection overrides the pipe for that stream; the shell returns to the prompt only after every segment finished; no zombie processes or leaked threads |

## E2E scenarios
All E2E tests run the installed start script (`build/install/java-shell/bin/java-shell`) with `ProcessBuilder` in a `@TempDir`, feed stdin, and check stdout, stderr, exit code and files. `PATH` is set to a temp dir of `#!/bin/sh` helper scripts plus `/bin:/usr/bin` for standard tools (`cat`, `wc`, `sort`, `ls`); `HOME` is a temp dir. Expected stdout includes the `$ ` prompts.

| ID | Scenario (given / when / then) | Entry point | Milestone |
|---|---|---|---|
| E1 | Given the installed shell, when stdin is `echo hi` then `exit`, then stdout is `$ hi\n$ `, stderr is empty, and the exit code is 0 | start script | M1 |
| E2 | Given a temp dir with a subdirectory `sub`, when the session runs `pwd`, `cd sub`, `pwd`, `cd ..`, `type echo`, `type nosuch`, `nosuch`, `exit`, then stdout shows the canonical dirs, `echo is a shell builtin`, `nosuch: not found`, `nosuch: command not found` (on **stdout**, as today), and exit code 0 | start script | M2 |
| E3 | Given a helper script `hello` on `PATH` that prints its args and `$PWD`, when the session runs `cd sub`, `hello 'a b' c`, `type hello`, `exit`, then the script's output shows the args `a b` and `c` and the `sub` dir, and `type` prints `hello is <abs path>` | start script | M2 |
| E4 | Given the installed shell, when stdin is an empty line, a blank line, `cd`, `type`, then EOF (no `exit`), then there is no stack trace, the shell re-prompts after each line, and the exit code is 0 | start script | M4 |
| E5 | Given the installed shell, when the session runs `cd /nonexistent`, `nosuch`, `type nosuch`, `exit`, then each error message appears on **stderr**, stdout holds only prompts, and the exit code is 0 | start script | M4 |
| E6 | Given a temp dir, when the session runs `echo one > out.txt`, `echo two >> out.txt`, `cat out.txt`, `cat missing 2> err.txt`, `echo x 1> o1.txt`, `exit`, then stdout shows `one` and `two` from `cat`, `out.txt` holds `one\ntwo\n`, `err.txt` holds cat's error, `o1.txt` holds `x\n`, and nothing extra is on stderr | start script | M5 |
| E7 | Given a subdirectory `sub`, when the session runs `cd sub`, `echo hi > f.txt`, `exit`, then `sub/f.txt` exists with `hi\n` and nothing was written in the starting dir | start script | M5 |
| E8 | Given the installed shell, when the session runs `echo a b c | wc -w`, `printf 'b\na\n' | sort | head -n 1`, `ls | type echo`, `exit`, then stdout shows `3` (trimmed), `a`, and `echo is a shell builtin` | start script | M6 |
| E9 | Given a file `in.txt` with `b\na\n`, when the session runs `cat in.txt | sort > out.txt`, `exit`, then `out.txt` holds `a\nb\n` and stdout holds only prompts | start script | M6 |

## Simpler alternatives
The plan above builds what was asked. These are smaller options for the human to pick from; none is applied unless chosen.

**Human decision (2026-11-29): none applied.** The builtin classes, `Parser`/`Executor` in M3, glued operators, builtins in any pipeline position with a pump thread, subshell semantics for `cd`/`exit`, the version catalog, Checkstyle and `integrationTest` process tests all stay as planned.

| Feature / module | Simpler option | Trade-off |
|---|---|---|
| Builtins as classes (M3) | Keep `Command` a functional interface and register builtins as lambdas/method refs in `Builtins` (one file instead of five `*Command` classes) | Fewer files; `cd` and `type` logic gets less room to grow, and per-builtin unit test classes are less natural |
| `Executor` + `Parser` before redirection (M3) | In M3, only extract `Tokenizer`, `PathResolver`, `ShellState`, builtins; add `Parser`/`Executor` when M5 needs them | Less up-front design; M5 then also restructures the dispatch code |
| Redirection syntax (M5) | Only recognize operators as separate words (`echo a > f`), not glued (`echo a>f`, `echo a 2>f`) | Much simpler tokenizer change; differs from bash for glued forms |
| Pipelines with builtins (M6) | Allow builtins only as the **last** segment (no stdin needed) or only as the **first** (buffer the output, no pump thread) | Removes most of the concurrency work; `echo x | ls | type echo`-style mixes would be rejected |
| Builtin output into a pipe (M6) | Buffer the builtin's whole output in memory and write it from the shell thread when the downstream reads it | No pump thread; a large output to a process that doesn't read stdin can block the shell |
| `cd`/`exit` inside a pipeline (M6) | Run them against the real `ShellState` (they take effect) | No state copy; differs from bash, where pipeline segments run in subshells |
| Version catalog (M1) | Inline the ~6 coordinates in `build.gradle.kts` instead of `gradle/libs.versions.toml` | One file less; the stack profile asks for the catalog |
| Checkstyle (M1) | Skip it; Spotless (formatting) + Error Prone + `-Xlint` already cover most of what it would catch here | One plugin and one config file less; loses naming/import checks. Human chose it, so it stays unless the human drops it |
| M2 process-level tests | Put them only in `e2eTest` (installed script) and have the tester run `e2eTest` per change during M3/M4 | No second harness; slower per-change runs and a deviation from `PROJECT.md`'s per-change levels |

## Proposed dependencies
Each needs its own install request at M1 time (exact version and command in the request); none is needed after M1. The JDK covers everything in M3-M6 (`ProcessBuilder`, `startPipeline`, `java.nio.file`, virtual threads).

| Name | Version | Type (dep / dev tool) | Purpose |
|---|---|---|---|
| Gradle wrapper (`gradle wrapper --gradle-version 9.8.0`, using the installed system Gradle) | 9.8.0 | dev tool | Reproducible build; generates `gradlew`, `gradle/wrapper/*` |
| JUnit Jupiter (BOM) + `junit-platform-launcher` (runtime) | latest stable 5.x at request time | test dep | Test framework for all three suites (PROJECT.md says JUnit 5) |
| AssertJ (`assertj-core`) | latest stable | test dep | Assertions |
| Spotless Gradle plugin (`com.diffplug.spotless`) + palantir-java-format | latest stable | dev tool | Formatting (`spotlessCheck` / `spotlessApply`) |
| Error Prone Gradle plugin (`net.ltgt.errorprone`) + `com.google.errorprone:error_prone_core` | latest stable that supports JDK 25 | dev tool | Bug-pattern checks in `compileJava` |
| Checkstyle (Gradle core plugin, tool `com.puppycrawl.tools:checkstyle`) | latest stable | dev tool | Naming, imports, braces; config trimmed so it doesn't fight palantir's 4-space formatting |
| Foojay toolchain resolver (`org.gradle.toolchains.foojay-resolver-convention`) | only if needed | dev tool | **Not proposed by default**: the installed JDK 25 should be auto-detected. Requested only if Gradle can't find it. |

## Risks
| Risk | Impact | Mitigation |
|---|---|---|
| Error Prone or `-Xlint:all -Werror` reject the existing code in M1 (likely: `DefaultCharset` on `new Scanner(System.in)`, `StringSplitter` on `pathEnv.split(...)`) | M1 can't build without source edits, and "fixing" `split` changes behavior (trailing empty `PATH` entries) | Narrow `@SuppressWarnings` with a reason comment in M1, real fix in M3 under the M2 tests (decision 2) |
| No tests exist to pin behavior during M1 | The move could change behavior silently | M1 is a mechanical move + format; re-run the baseline smoke transcript; E1 smoke test; M2 pins everything before any logic change |
| `.gitignore` has `*.jar` | `gradle/wrapper/gradle-wrapper.jar` would not be committed, so a fresh clone can't build | M1 adds `!gradle/wrapper/gradle-wrapper.jar`, `build/`, `.gradle/` (developer edits the file; the human commits) |
| Process-level characterization only in `e2eTest` | M3/M4 regressions only found at the milestone gate | Subprocess harness in `integrationTest` (runs per change) |
| Tests depend on the developer's real `PATH`/`HOME`/tools | Flaky or machine-specific tests | Subprocess env set explicitly; helper scripts in `@TempDir`; only POSIX tools in `/bin:/usr/bin`; `wc` output trimmed (macOS pads it) |
| `/tmp` is a symlink on macOS | `pwd`/`cd` assertions fail on canonical paths | Compare against `toRealPath()` of the temp dir |
| Tokenizer return type changes in M5 (`List<String>` → `List<Token>`) | M2/M3 tokenizer tests need migrating | Migrate the same cases in the M5 change subtask (AC0); never delete a case |
| Redirection targets resolved against the JVM cwd instead of the shell's `cd` dir | Files written to the wrong place | Explicit acceptance criterion + E7 |
| Redirection: truncating the wrong file, partially created files, unclosed handles | Data loss, handle leaks | Risk: high + audit; try-with-resources; open targets before running; test that a failing open doesn't run the command |
| Pipelines: deadlock on full pipe buffers, zombie processes, leaked threads, interrupt handling | Shell hangs or leaks resources | Risk: high + audit; `startPipeline`; one pump thread per builtin segment; wait for all; destroy on failure; `@Timeout` on every pipeline test; restore the interrupt flag |
| Stderr move (M4) breaks the M2 tests that pin errors on stdout | Expected; looks like a regression | Tracked as its own acceptance criterion; the pinned tests are updated in that subtask, with the change called out in the approval summary |
| Interactive behavior (TTY programs) can't be covered by automated tests | Regression in `inheritIO` handling unseen | Keep `inheritIO` for single commands without redirection; a manual smoke check (`vim`/`less`) is listed in the M3 and M5 approval summaries |

Stack risk triggers that will make subtasks `Risk: high` in Mode B: `cd` and redirection path handling from input (M3, M4, M5), command names with `/` resolved from input (M4-06), process I/O in external execution (M3, M5), concurrency and process lifecycles in pipelines (M6).

## Open questions
None open. All seven were resolved by the human on 2026-11-29 (every recommendation accepted):
1. **M1 AC0:** the baseline smoke transcript is re-run against `installDist` after the move, plus the E1 smoke test.
2. **Lint findings on existing code in M1:** narrow `@SuppressWarnings("<Check>")` with a reason comment in M1; fixed in M3 under the M2 tests.
3. **Process-level characterization tests:** in `integrationTest` (subprocess `java -cp … shell.Main`), so they run per change.
4. **M4 semantics (bash):** `cd` with no argument goes to `HOME`; `HOME` unset → `cd: HOME not set` on stderr, dir unchanged (for `cd`, `cd ~`, `cd ~/x`); `type` with no argument prints nothing; EOF exits 0 silently; `<cmd>: command not found` also goes to stderr; the wording is kept and only the stream changes.
5. **M5 redirection:** glued operators supported (`echo a>f`, `echo a 2>f`); repeated redirections create every target in order and the last one wins; missing parent dir → `<target>: No such file or directory` on stderr and the command doesn't run.
6. **M6 pipelines:** builtins in any position (virtual-thread pump); `cd`/`exit` in a pipeline have no effect on the shell; redirections inside segments allowed; empty segments → `syntax error near unexpected token '|'`.
7. **Exit status:** stays a non-goal.

Backfill: all five parts approved. Simplifications: none.

Decisions at SUBTASKS approval (human, 2026-11-29):
8. **Process → builtin in a pipeline (M6-04 AC6):** the process gets a pipe whose read end is closed when the builtin finishes, replacing `Redirect.DISCARD` (Architecture note updated).
9. **Command names with `/`:** fixed in a new M4 change subtask (M4-06), bash semantics (see M4). It is no longer a follow-up.
10. **Bash-style assumptions** from the subtasks report are accepted (missing-target wording, open-failure wording and stream, redirections before lookup, `3>f`, not-found pipeline segment, interrupt destroys a pipeline, empty `HOME` not pinned, empty `PATH` entries pinned as observed), **except `2>&1`**: fd duplication is a syntax error on stderr, the command doesn't run, and no file named `&1` is created (M5-01, M5-02).
11. **Status value** `pending` is fine.

## Status: approved (2026-11-29; amended with decisions 8-11 at SUBTASKS approval, 2026-11-29)

## Changelog
- 2026-11-29: initial Mode D plan (planner)
- 2026-11-29: human approved; decisions 1-7 recorded, open questions resolved, no simplifications applied, backfill set fixed to all five parts; Parser moved to M3 to match the "keep Parser/Executor in M3" decision (planner)
- 2026-11-29: SUBTASKS approval decisions 8-11 recorded (planner): Architecture note now uses a pipe closed after the builtin instead of `Redirect.DISCARD` for process → builtin (8); command names with `/` added to Goals, pre-existing failures and M4 (new subtask M4-06), M4 integration point extended, no longer a follow-up (9); fd duplication `2>&1` becomes a syntax error in M5 (Non-goals, M5, M5 integration point, `Token.FdDup`), other bash-style assumptions accepted (10); `pending` status confirmed (11)
