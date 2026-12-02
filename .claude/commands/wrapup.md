---
description: Run Phase 3, the final test, analysis, and docs pass, once all subtasks are done.
---

Check that every subtask in `.agents/SUBTASKS.md` is `done` and every milestone gate has `passed`. If not, list what's outstanding and stop.

## Phase 3: Wrap-up
1. `tester` (Step: gate) runs all levels (unit, integration, E2E) from a clean build, timed.
2. `analyzer` does a whole-project pass.
3. `documentor` (sonnet / medium) does the wrap-up docs: README, architecture, usage.

Route any failure through the normal fix loop (3-attempt cap, then 🛑 me). Finish with a final report: pass counts and durations per level, the analyzer verdict, and the docs changed.
