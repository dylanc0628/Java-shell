---
description: Start a new project. Runs discovery, then the planner (Phase 0 and Phase 1).
argument-hint: <short project description>
---

Project idea: $ARGUMENTS

If the repo already contains source code, stop and recommend `/adopt` instead.

## Phase 0: Discovery (you)
1. Create `.agents/` and `.agents/reports/` if they're missing, and an empty `.agents/INVARIANTS.md` (a `# Invariants` heading only).
2. Interview me in batches of 4 questions or fewer, each with a recommended option and a one-line reason. Cover:
   - Purpose, users, core features, explicit non-goals
   - Which parts of the fixed stack exist (`.claude/reference/stack-java-gradle.md`: plain Java, Gradle, PostgreSQL), versions, and build details. For a multi-part project, which parts exist and where they live.
   - Architecture style (library, CLI, service; monolith or modules)
   - Database: PostgreSQL (version, access library, migration tool from the profile), or none
   - Libraries and the doc tool
   - Test levels: unit (always), integration, E2E. For each: framework, folder, command, and when it runs. Recommend levels that fit the project type.
   - Lint and static analysis tools
   - Style: base guide, naming, formatting, language rules
   - Target platforms, performance or security constraints, existing code to integrate with
3. Write `.agents/PROJECT.md` and `.agents/STYLE.md` from `.claude/templates/`. 🛑 Ask me to approve both.

## Phase 1: Planning
4. `planner` writes `PLAN.md`. 🛑 I approve or request changes (loop through `planner`).
5. `planner` breaks it into subtasks in `SUBTASKS.md`, each with a level, a kind, acceptance criteria and a risk flag. Each milestone ends with an integration subtask, and E2E subtasks cover the scenarios in `PLAN.md`. 🛑 I approve or request changes.

Stop after the subtasks are approved. Tell me to run `/next`.
