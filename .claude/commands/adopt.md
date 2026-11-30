---
description: Bring the TDD framework into an existing, in-progress project. Inspects the repo, captures a baseline, and plans the remaining work (Phase 0A and Phase 1).
argument-hint: [what you want to do next with this project]
---

Goal for this project (optional): $ARGUMENTS

Follow CLAUDE.md **Phase 0A: Adopt** and then Phase 1:
1. Create `.agents/` and `.agents/reports/` if they're missing.
2. **Inspect** the repo yourself (read-only) and pre-fill `.agents/PROJECT.md` and `.agents/STYLE.md` from what already exists. Use `.claude/reference/stack-java-gradle.md` only to fill gaps. If the repo isn't plain Java (no application framework) built with Gradle, PostgreSQL, stop and tell me.
3. Ask me **only** about gaps and conflicts, in batches of 4 or fewer, each with a recommended option. Then ask me to approve both files.
4. **Baseline:** have `tester` (Step: baseline) and `analyzer` (Mode: baseline) capture the current state in `.agents/BASELINE.md`. Show me the summary.
5. Have `planner` (Mode D: inventory) write `PLAN.md` from the current state, and ask me to approve it, including which modules get backfill tests.
6. Have `planner` write `SUBTASKS.md` and ask me to approve it.
Stop after the subtasks are approved. Tell me to run `/next`.
