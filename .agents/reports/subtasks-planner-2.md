# subtasks · plan (revise) · planner · attempt 2

**Result:** DONE

## Did
Applied the human's SUBTASKS approval decisions (2026-11-29), recorded in PLAN.md as decisions 8-11:
1. **Decision 8 (M6-04 AC6):** the PLAN.md Architecture note now says a process piping into a builtin gets `Redirect.PIPE`, and its read end is closed when the builtin finishes. This replaces `Redirect.DISCARD`. The M6 integration-point row and the M6-04 note were updated to match.
2. **Decision 9 (names with `/`):** added the new subtask **M4-06 "Command names containing `/`"**.
   - Kind: change. Type: integration. **Risk: high**, because a path from user input decides which file runs and relative names must resolve against the shell's cwd.
   - Depends on: M3-INT, M4-03.
   - AC0 is the M2-05 AC5 suspected-bug pins, which this subtask updates. AC1-AC8 cover: absolute names, relative names (`./x`, `../sub/x`, `bin/x`) against the shell's cwd with a decoy in the JVM's start dir, `PATH` not searched, and the errors `No such file or directory` / `Permission denied` / `Is a directory` / the existing `failed to execute`, all on stderr. `type` prints `<name> is <name>` (as typed) or `<name>: not found` on stderr. Names without `/` are unchanged.
   - M4-INT now depends on M4-06. It gains AC5 (`type` and execution agree after `cd`), and AC1/AC4 are extended. Its risk is raised to high for the same reason as M4-06.
   - In PLAN.md the feature was added to Goals, the pre-existing failures table, the M4 milestone semantics, the M4 integration point and the stack risk line. M2-05 AC5 now points at M4-06.
   - PLAN.md had no out-of-scope entry for it to remove. The follow-up only existed in `subtasks-planner.md`, and decision 9 in PLAN.md says it is no longer a follow-up.
3. **Decision 10 (bash assumptions accepted, except `2>&1`):**
   - M5-01 AC7: an unquoted `&` right after a redirection operator (glued, or starting the next word) becomes one fd-duplication token. Covered forms: `2>&1`, `>&2`, `1>>&2`, `2>&-`, `2> &1`, `a>&1`.
   - M5-01 AC8: `&` elsewhere stays a word character (`echo a&b`).
   - M5-02 AC8: the parser throws `syntax error: fd duplication (<text>) is not supported`.
   - M5-02 AC9: `Shell` prints it on stderr, runs nothing and creates no file (no `&1`, and no `f` for `echo a > f 2>&1`).
   - M5-INT AC8: the same check through the subprocess.
   - fd duplication stays in Non-goals, with a note that it is rejected. PLAN.md's `Token` sketch gains `FdDup(String text)`.
   - The notes for the other assumptions (M5-01, M5-02, M5-03, M5-04, M6-03, M4-05 empty `HOME`) now say "accepted (decision 10)".
4. **Decision 11:** status `pending` confirmed.

SUBTASKS.md is marked `## Approved: 2026-11-29`, and both files have changelog lines. PLAN.md's status line notes the amendment.

## Files changed
- `/home/dylanchilders/src/Java-shell/.agents/PLAN.md`
- `/home/dylanchilders/src/Java-shell/.agents/SUBTASKS.md`

## Commands run
```
none (read-only inspection of PLAN.md, SUBTASKS.md, subtasks-planner.md, src/Main.java)
```

## Findings / diagnosis
Points the human may want to see. M4-06 and the fd-duplication ACs were written under the human's decisions, but they haven't been reviewed AC by AC.
1. **M4-06 `argv[0]`.** The suggested design passes the resolved absolute path to `ProcessBuilder`, so the JDK never resolves a relative program name against the JVM's cwd or `PATH`. The child then sees an absolute `$0`, while bash passes the name as typed. No AC depends on this. Flagged for the auditor.
2. **M4-06 `type` wording.** It keeps the shell's existing `<name>: not found`; bash's is `bash: type: <name>: not found`. This follows decision 4 (wording unchanged).
3. **Quoted `&` after a redirect (M5-01 AC8).** `2>'&1'` and `2>\&1` write to a file named `&1`, as in bash, because the name was explicitly quoted. The "no `&1` file" rule applies to the unquoted fd-duplication forms. If the human wants quoted forms rejected too, M5-01 AC8 changes.
4. **`&>f` / `&>>f` (not covered by any decision).** These tokenize as `Word(&) Op(STDOUT) Word(f)`, so the shell runs a command named `&` and writes `&: command not found` into `f`. Not pinned. The human may want this treated as a syntax error like fd duplication.
5. **No new E2E scenario for M4-06.** Coverage is the M4-06 subprocess AC2 plus M4-INT AC5. An E2E scenario could be added if the human wants one.

## Simplicity notes (Ponytail)
- M4-06 reuses `PathResolver`, `TypeCommand` and `Executor`. No new classes or dependencies.
- fd duplication is only recognized so that it can be rejected. There is no fd-dup implementation.
- Requirements I think are unnecessary (built anyway): none.

## Assumptions
- M4-06 also covers directories (`<cmd>: Is a directory`, bash wording) and relative names without a leading `./` (`bin/hello`). Both are bash behavior, under "follow bash".
- `2> &1` (with a space) is also rejected as fd duplication. Bash rejects it as a syntax error too, and accepting it would create the `&1` file the human ruled out.

## Install request (if any; you stop here until it's approved)
- None.

## Out of scope / follow-ups
- `&>` / `&>>` handling (finding 4).

## Hand-off
Next: orchestrator. Optionally show the human findings 3-4 and the new M4-06 ACs. Then start M1-01 (red: tester).
