---
description: Run the full TDD loop for the next ready subtask (or the given ID) until it reaches the approval gate.
argument-hint: [subtask ID]
---

Subtask ID: $ARGUMENTS
If no ID was given, use the first subtask in `.agents/SUBTASKS.md` whose status is `pending` and whose dependencies are all `done`.

Follow CLAUDE.md Phase 2 for this subtask, at its level and kind:
- `new` / `change`: characterize (`change` only) → red → green (3-attempt cap), repeated until every AC is met → refactor → analyze → audit (`Risk: high` only) → 🛑 approval gate.
- `backfill`: characterize → analyze → audit (`Risk: high` only) → 🛑 approval gate.
- `tooling`: developer implements every AC in one pass → tester checks each AC → analyze → 🛑 approval gate.

Relay between agents automatically. Stop only for: approval, a blocked subtask (3 failed attempts), an install request, or a disagreement between agents that needs me.

After I approve: add any invariants I confirmed to `.agents/INVARIANTS.md`; run `documentor` only if step 7 calls for it; run the timed regression and show me the result, the total time and the full `Regression runs` table; mark the subtask `done`; run the milestone gate if this completes a milestone; then commit as in Phase 2 step 9. Don't push.
