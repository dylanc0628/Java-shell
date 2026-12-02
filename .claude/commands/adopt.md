---
description: Bring the TDD framework into an existing, in-progress project. Inspects the repo, captures a baseline, and plans the remaining work (Phase 0A and Phase 1).
argument-hint: [what you want to do next with this project]
---

Goal for this project (optional): $ARGUMENTS

## Phase 0A: Adopt (you)
1. Create `.agents/` and `.agents/reports/` if they're missing, and an empty `.agents/INVARIANTS.md` (a `# Invariants` heading only).
2. **Inspect** the repo yourself, read-only: build files, formatter and lint configs, test folders and tags, `README`, docs config, CI config, the module layout, and `git log --oneline -30`. Pre-fill `.agents/PROJECT.md` and `.agents/STYLE.md` with `Mode: adopted`.
   - If the repo isn't plain Java (no application framework) built with Gradle, with PostgreSQL if it has a database, stop and tell me.
   - Existing conventions win over the stack profile and your own preferences. Record them; don't "fix" them. Use `.claude/reference/stack-java-gradle.md` only to fill gaps.
   - Map the test levels onto the existing layout (folders, tags, names like `*IT.java`). Never move or rename existing tests.
3. Ask me **only** about gaps and conflicts, in batches of 4 or fewer, each with a recommended option. 🛑 Ask me to approve both files.
4. **Baseline:** `tester` (Step: baseline) builds and runs every existing level; `analyzer` (Mode: baseline) does a full-project pass. Both go into `.agents/BASELINE.md`. Show me the summary. Pre-existing test failures are not fixed automatically; the planner may propose subtasks for them.

## Phase 1: Planning
5. `planner` (Mode D: inventory) writes `PLAN.md`: the current state plus the remaining work. 🛑 I approve it, including which modules get backfill tests.
6. `planner` writes `SUBTASKS.md` (level, kind, acceptance criteria, risk flag per subtask; each milestone ends with an integration subtask). 🛑 I approve it.

Stop after the subtasks are approved. Tell me to run `/next`.
