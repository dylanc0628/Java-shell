---
description: Run Phase 3, the final test, analysis, and docs pass, once all subtasks are done.
---

Check that every subtask in `.agents/SUBTASKS.md` is `done` and every milestone gate has `passed`. If not, list what's outstanding and stop.
Otherwise follow CLAUDE.md Phase 3: `tester` runs all test levels (unit, integration, E2E) from a clean build, `analyzer` does a project-wide pass, `documentor` does the wrap-up docs. Route any failures through the normal fix loop. Finish with a final report to me.
