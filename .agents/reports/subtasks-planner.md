# subtasks · plan · planner · attempt 1

**Result:** DONE

## Did
- Recorded the human's 2026-11-29 decisions in `.agents/PLAN.md`: open questions 1-7 resolved, backfill set fixed to all five parts, "Simpler alternatives: none applied", M4/M5/M6 semantics written into the milestones, `Status: approved (2026-11-29)`, changelog line added. `Parser` is now listed under M3 (the human kept "Parser/Executor in M3"), so M5 is a `change` of the parser instead of `new`.
- Wrote `.agents/SUBTASKS.md` (template format): 49 subtasks across M1-M6. Each milestone ends with `<M>-INT`. E1-E9 are covered by `M1-E1`, `M2-E2`, `M2-E3`, `M4-E4`, `M4-E5`, `M5-E6`, `M5-E7`, `M6-E8`, `M6-E9`. Every `change` subtask starts with AC0. M1 subtasks list their install requests in order: wrapper, then JUnit BOM/launcher, then AssertJ (M1-01), Spotless + palantir (M1-03), Error Prone (M1-04), Checkstyle tool version (M1-05).
- Risk: high for 22 subtasks: PathResolver, CdCommand, Executor, M3-INT, M4-05 (cd/HOME), and every M5/M6 subtask including their E2E and INT subtasks. All M2 backfill subtasks are normal (tests only).

## Files changed
- `.agents/PLAN.md`: decisions recorded, approved status, changelog
- `.agents/SUBTASKS.md`: created

## Commands run
```
none (read-only inspection of PLAN/PROJECT/STYLE/BASELINE/profile/templates/src/Main.java)
```

## Findings / diagnosis
Found while reading `src/Main.java`. The human should look at these when approving SUBTASKS.md:
1. **`DISCARD` design would hang the shell (M6-04 AC6).** With `Redirect.DISCARD` for a process that pipes into a builtin, as PLAN.md describes, `yes | echo x` never ends. Proposal: give that process a pipe and close the read end when the builtin finishes, so the producer gets SIGPIPE as in bash. This is an implementation detail, not a scope change, but it differs from the approved PLAN text.
2. **Empty PATH entries (M2-05 AC4).** `new File("", cmd)` resolves against `/` on Unix, not the cwd as PLAN.md assumed. The tester pins whatever is observed.
3. **Commands with `/` (M2-05 AC5).** `/bin/sh` or `./x` are joined to each PATH dir (`new File(dir, "/bin/sh")`), so absolute commands are "not found". Pinned as a suspected bug. **No fix is planned**, because it's not in the approved scope. The human may want a fix subtask.
4. **`cd ~/x` with HOME unset** probably prints `cd: null/x: No such file or directory` today rather than an NPE (only `cd ~` NPEs). It's pinned as observed, and M4-05 replaces both with `cd: HOME not set`.
5. **`Path` vs `File` in M3-02.** `Path.resolve` treats absolute and empty parts differently from `new File(dir, cmd)`. AC4 makes any difference a behavior change that needs the human.
6. **`PROJECT.md` lint command** lists only `checkstyleMain checkstyleTest`. The orchestrator may want to add `checkstyleIntegrationTest checkstyleE2eTest`.
7. **E2E launcher needs `JAVA_HOME`.** The Gradle start script needs `JAVA_HOME` or `java` on `PATH`, and the SDKMAN JDK isn't in `/bin:/usr/bin`. This is noted in Shared test conventions.

## Simplicity notes (Ponytail)
- Ladder rung used: JDK only, and no new dependencies beyond PLAN.md's list. `Redirection` is created in M3-07 only if the developer keeps the PLAN record shape.
- Removed / reused instead of written: none (the human chose no simplifications).
- `ponytail:` comments added: n/a
- Requirements I think are unnecessary (built anyway): none.

## Assumptions
Each is marked in the subtask Notes and should be confirmed or vetoed at SUBTASKS approval:
- **Status value:** subtasks use the template's initial status `pending`, which is the template's term for "todo".
- **Missing redirect target wording (M5-02):** same bash pattern as decision 6, `syntax error near unexpected token 'newline'` / `'>'`.
- **Other open failures (M5-03 AC7):** bash wording, `<target>: Is a directory` / `Permission denied`; an empty target gives `: No such file or directory`.
- **Where open-failure messages go (M5-03):** always the shell's stderr, even after an earlier `2>`.
- **Redirections before command lookup (M5-04 AC7):** `nosuch 2> e` writes `command not found` into `e`, as bash does.
- **Unsupported fds (M5-01):** `3>f` treats `3` as a word. `2>&1` would create a file named `&1`; the human should decide whether that becomes a syntax error.
- **Not-found segment in a pipeline (M6-03 AC6):** the other segments still run, as in bash.
- **Interrupt during a pipeline (M6-03 AC8):** destroys the started processes, per PLAN's "destroy on failure". Single commands (M3) keep today's behavior and leave the child running.
- **Empty `HOME`:** not pinned, because no decision covers it.

## Install request (if any; you stop here until it's approved)
- None from the planner. The M1 developer files them as listed in M1-01, M1-03, M1-04 and M1-05.

## Out of scope / follow-ups
- Absolute or relative command paths (`/bin/ls`, `./x`) don't run (finding 3). A possible future change subtask.

## Hand-off
Next: orchestrator. Present SUBTASKS.md to the human for approval (🛑), together with findings 1-3 and the assumptions list. After approval, start M1-01 (red: tester).
