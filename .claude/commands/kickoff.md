---
description: Start a new project. Runs discovery, then the planner (Phase 0 and Phase 1).
argument-hint: <short project description>
---

Project idea: $ARGUMENTS

If the repo already contains source code, stop and recommend `/adopt` instead.

Follow CLAUDE.md Phase 0 and Phase 1:
1. Create `.agents/` and `.agents/reports/` if they're missing.
2. Run discovery: ask clarifying questions in batches of 4 or fewer, each with a recommended option. Cover purpose, language, architecture, database, libraries, test levels (unit / integration / E2E), linting, style, docs, and constraints.
3. Write `.agents/PROJECT.md` and `.agents/STYLE.md` from their templates and ask me to approve both.
4. Have `planner` write `PLAN.md` and ask me to approve it.
5. Have `planner` write `SUBTASKS.md` and ask me to approve it.
Stop after the subtasks are approved.
