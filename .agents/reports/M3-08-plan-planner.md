# M3-08 · plan (Mode C: revise) · planner

**Result:** M3-08 revised in `.agents/SUBTASKS.md`. I made targeted edits to the M3-08 section and added one Changelog line. The index row is unchanged: kind, type, risk `high` and dependencies all stay the same. Re-approval and one answer from the human (Q1) are needed.

## Did
- Read PROJECT.md, STYLE.md, PLAN.md, the stack profile, SUBTASKS.md (M2-05, M2-06, M3-02, M3-06, M3-08, M3-INT, M4-06, M4-INT), the M3-02 audit reports (attempt 1, first advisory finding and missing test 6; attempt 2, carried finding A1 including the non-ASCII facet E-B), the current `PathResolver.java` and `Main.java`, and the relative-entry pin in `PathLookupIT`.
- Turned the human decision of 2026-12-01 into acceptance criteria: after M3-08, `type` and execution resolve the same file from the same `ShellState` `PATH`.

## Diff summary of the criteria
| AC | Change |
|---|---|
| AC0-AC7 | **Unchanged** (none narrowed). |
| AC0b | **New.** Process-level characterization pins of today's divergence in `PathLookupIT` (`suspected-bug`), green before the change: (i) empty entry `":<d2>"`: `type` → `<d2>/tool`, exec → start-dir copy; (ii) `PATH=rel` with `cd other`: `type` → `S/rel/tool`, exec → `S/other/rel/tool`; (iii) bad interpreter in `<d1>` falls through to `<d2>` (pin what is observed); (iv) a name with `/` joined to a `PATH` entry: `type` → `<p>/bin/tool`, exec → start-dir decoy (pin what is observed); (v) Linux-only, unrepresentable `dé` entry: `type` → `<d2>/tool`, exec → `dé` copy (pin what is observed). This subtask updates the pins to the new behavior rather than deleting them, and the change goes in the approval summary. |
| AC8 | **New.** `Executor` calls `PathResolver` once with the state's `PATH` and starts the returned absolute path (its `toString()`, byte-identical to what `type` prints). No JDK name search and no `System.getenv("PATH")`. New results for the pins: (i) `<d2>/tool`; (ii) depends on Q1; (iii) `tool: failed to execute` with no fall-through; (iv) `<p>/bin/tool` (interim until M4-06); (v) `<d2>/tool`. |
| AC9 | **New.** The child's `argv[0]`/`$0` is that same absolute path string, and `argv[1..]` are unchanged. Test: a helper writes `$0`, which must equal the path `type` printed. |
| Risk reason | Adds "decides which file is executed for a `PATH` lookup". Still `high`. |
| Files | Adds `PathLookupIT.java`. Also `PathResolver.java` and `PathResolverTest.java`, but only if Q1 = (b). |
| Notes | Added: the human decision; how the JDK searches (`JDK_execvpe` uses the **JVM's** `PATH`, empty entry → `./`, relative entries → `pb.directory`, `ENOENT` → next dir); `argv[0]` consequences and rejected alternatives; the M3-02 contract carried over to execution; check/use; encoding round trip; why (ii) is tested only at process level; Q1. |

## Key findings while planning
- **The original AC3 already needed this change.** In the JDK source (`childproc.c`: "We must search PATH (parent's, not child's)"), a bare program name is searched on the JVM's own `PATH`. An in-process `ExecutorIT` whose state `PATH` holds a temp bin that isn't on the Gradle worker's `PATH` would get `IOException` → `failed to execute`. Executing the resolved absolute path fixes that. This is my reading of the JDK source, so the tester should confirm it in the red step.
- **`argv[0]` changes.** `ProcessBuilder` uses the program string as `argv[0]`, and there's no JDK way to separate the two. Today binaries see `tool`, and scripts see the JDK-built `<entry>/tool` as `$0`. After AC8 both see the absolute path. Bash passes the typed name. Keeping the typed name would need FFM `posix_spawn` or an `exec -a` wrapper, which isn't POSIX `sh`. I rejected both as out of proportion. This matches M4-06's existing note.
- **Consistency with the M3-02 contract.** Execution now follows it exactly: empty entries → `/` (so a cwd copy is never run through an empty entry, unlike bash), relative entries → the JVM start dir (pending Q1), `PATH=""` → `command not found`, and an unrepresentable candidate → no match, which also fixes the E-B divergence.
- **Consistency with M4-06.** It's compatible. Until M4-06, names containing `/` still go through `PathResolver` joining (M2-05 AC5 mechanics), so AC8(iv) makes execution follow `type` for those too. M4-06 later bypasses `PATH` for them. M4-06's `argv[0]` suggestion is now decided by M3-08 AC9. The M2-05 AC5 pins (`/bin/sh -c true` → `command not found` when no `<PATH dir>/bin/sh` exists) are not affected.
- **Behavior change beyond the two cases the human named:** (iii). A bad interpreter in an earlier dir no longer falls through to a later dir's copy; it prints `failed to execute`, which is what `type` implies. (iv) and (v) are also changes in what runs. All of them follow from "same file", and the approval summary lists them.

## Open questions (for the human)
1. **Q1, relative `PATH` entries after `cd` (the plan doesn't settle this):**
   - (a) **Recommended:** resolve against the JVM start dir. This keeps the M3-02 pin and the existing `PathLookupIT` relative-entry test, and `cd` can't change which binary a name runs. It differs from bash.
   - (b) Resolve against `state.currentDir()` at lookup time, like bash. `PathResolver` gets a base-dir parameter, the M3-02 relative-entry pins and the `type` output after `cd` change, and the scope grows by `PathResolver` plus its tests.
   - (c) Ignore relative entries. Not recommended: it changes pinned behavior beyond this decision.
   AC8(ii) is written for both (a) and (b) and marked `pending Q1`.
2. **Q2, `argv[0]`:** accept the absolute path as the child's `argv[0]`/`$0` (AC9)? Recommended: yes.
3. **Q3, empty entries:** with M3-02's "empty entry → `/`" rule now also used for execution, a copy in the cwd never runs through an empty `PATH` entry (bash would run it). Confirm? Recommended: yes, it removes the cwd-hijack path the auditor found.
4. **Q4, no fall-through on start failure** (AC8(iii)): confirm that `tool: failed to execute` is wanted rather than silently running a later dir's copy. Recommended: yes.
5. **Q5, M4-06 follow-up:** should I revise M4-06 separately? It would add the M3-08 AC0b(iv)/AC8(iv) test (slash name joined to a `PATH` entry) to its AC0 list of pins to update, and mark its `argv[0]` note as decided by M3-08 AC9. I didn't edit M4-06, per the instructions.

## Simplicity notes (Ponytail lite)
- AC8 makes the code simpler: one lookup, and `Optional<Path>` goes straight into `ProcessBuilder`. There's no second search to reason about. No new dependencies.
- A simpler alternative for the human: drop AC0b and change the behavior straight away under AC8, without pinning the old divergence first. It would save about 5 process tests, but there would be no proof that the fix changed anything, and the adopted-project `AC0` rule would be weakened. Not recommended; listed only so you can choose.

## Assumptions
- Expected values in AC0b (iii)-(v) are derived from the JDK source and the auditor's experiments, so the ACs say "pin what is observed".
- `ShellState`'s initial `currentDir` equals the JVM's `user.dir` in production (M3-09 AC3), so under Q1 (a) "JVM start dir" is the shell's start dir at process level.

## Files changed
- `/home/dylanchilders/src/Java-shell/.agents/SUBTASKS.md`: M3-08 section, plus one Changelog line.
- `/home/dylanchilders/src/Java-shell/.agents/reports/M3-08-plan-planner.md`: this report.
