# M3-08 & M4-06 · plan (Mode C: revise) · planner · attempt 2

**Result:** DONE

## Did
- Read `.agents/HANDOFF.md`, `.agents/SUBTASKS.md`, `.agents/reports/M3-08-plan-planner.md`, `.agents/PLAN.md`, `.agents/PROJECT.md`, and the stack/simplicity references.
- Recorded the human's approved Q1–Q5 spec answers (2026-12-01) into `M3-08` in `.agents/SUBTASKS.md`:
  - Removed the conditional `If the human picks Q1 option (b)` files (`PathResolver.java`, `PathResolverTest.java`) from `Files (expected)`.
  - Resolved `AC8(ii)` unambiguously (`type tool` prints `S/rel/tool` and `tool` runs `S/rel/tool`; `S/other/rel` marker is absent; relative `PATH` entries resolve against the JVM start dir `user.dir` for both `type` and exec) and confirmed `AC8(i)` (Q3: empty `PATH` entry never runs a cwd copy), `AC8(iii)` (Q4: start failure prints `<cmd>: failed to execute` with no fallthrough), and `AC9` (Q2: resolved absolute path as `argv[0]`/`$0`).
  - Replaced the open Q1 note in `M3-08` `Notes / assumptions` with the approved Q1–Q5 decision record marking the `M3-08` spec revision approved.
- Updated `M4-06` in `.agents/SUBTASKS.md` per Q5: added `M3-08` AC0b(iv)/AC8(iv) (`bin/tool` slash-name lookup and exec in `PathLookupIT`) to `AC0` pins to update, and marked its `argv[0]` note decided by `M3-08` `AC9`.
- Appended a `2026-12-23` `Changelog` entry at the bottom of `.agents/SUBTASKS.md`.

## Files changed
- `.agents/SUBTASKS.md`: updated `M3-08` (`Files (expected)`, `AC8(i)-(iii)`, `Notes / assumptions`), `M4-06` (`AC0`, `Notes / assumptions`), and `Changelog`.
- `.agents/reports/M3-08-plan-planner-2.md`: this report.
