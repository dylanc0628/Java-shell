---
description: Run the full TDD loop for the next ready subtask (or the given ID) until it reaches the approval gate.
argument-hint: [subtask ID]
---

Subtask ID: $ARGUMENTS
If no ID was given, use the first subtask in `.agents/SUBTASKS.md` whose status is `pending` and whose dependencies are all `done`.

Follow CLAUDE.md Phase 2 for this subtask, at its `Type` level:
characterize (change/backfill only) → red → green (3-attempt cap) → repeat until all acceptance criteria are met → refactor → verify → analyze → audit (Risk: high only; otherwise skip) → stop at the approval gate with a summary.

Relay between agents automatically. Only stop for: approval, a blocked subtask (3 failed attempts), or a disagreement between agents that needs me.
After I approve, run `documentor`, then the `tester` regression step (full suite, all levels, timed; log it in the `Regression runs` table in SUBTASKS.md), and mark the subtask done. Tell me the regression result and total test time, and show me the full timed `Regression runs` table (with the new row) before you commit or ask to commit. If that completes its milestone, run the milestone gate. Then add and commit the subtask's files (CLAUDE.md Phase 2, step 9: stage by path, message `Task <ID> finished`, or `Task <ID> finished, <milestone> gate passed`). Do not push.
