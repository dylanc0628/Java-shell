---
name: tdd-kickoff
description: >-
  Starts a brand-new project under the TDD Multi-Agent Workflow (Phase 0 discovery and Phase 1 planning). Use when the user asks to kick off, initialize, or start a new project with the TDD workflow (including shorthand like "kickoff" or "/kickoff").
---

# TDD Workflow: Kickoff (New Project)

Apply this procedure to the project idea described in the user's message.

If the repository already contains application source code, **stop** and recommend using the `tdd-adopt` skill instead.

## Phase 0: Discovery (Orchestrator)
1. Create `.agents/` and `.agents/reports/` if missing, and create `.agents/INVARIANTS.md` containing `# Invariants` if it doesn't exist yet.
2. Interview the user in batches of **4 questions or fewer** using the `ask_question` tool where multiple-choice fits (putting the recommended option first, prefixed with `(Recommended)` and a brief reason). Cover:
   - Purpose, users, core features, and explicit non-goals
   - Which parts of the stack exist (`.agents/plugins/tdd-workflow/reference/stack-java-gradle.md`: plain Java, Gradle, optional PostgreSQL), versions, and multi-module vs. single-module layout
   - Architecture style (library, CLI, or service)
   - Database: PostgreSQL (version, access library, Flyway migrations) or none
   - Approved libraries and documentation tool (Javadoc)
   - Test levels: unit (always), integration, E2E — framework, source set/folder, Gradle task, and when each level runs
   - Lint, formatting, and static-analysis tools (Spotless, Checkstyle, Error Prone, `-Xlint:all -Werror`)
   - Style conventions: base guide, naming, formatting, language rules
   - Target platforms, performance or security constraints, and external integrations
3. Write `.agents/PROJECT.md` and `.agents/STYLE.md` using `.agents/plugins/tdd-workflow/templates/PROJECT.md` and `.agents/plugins/tdd-workflow/templates/STYLE.md`.
4. 🛑 **Approval Gate:** Ask the user to review and approve both `.agents/PROJECT.md` and `.agents/STYLE.md` before proceeding.

## Phase 1: Planning (`planner` subagent)
5. Invoke `planner` (`Model="Gemini Carbon (High)"`, Mode A) to write `.agents/PLAN.md`.
   - 🛑 Present a concise summary and link `.agents/PLAN.md` for human approval (looping back through `planner` Mode C if the user requests changes).
6. Once `PLAN.md` is approved, invoke `planner` (`Model="Gemini Carbon (High)"`, Mode B) to break the plan into ordered subtasks in `.agents/SUBTASKS.md`, each with `Kind`, `Type`, acceptance criteria, and `Risk` flag (ending each milestone with `<M>-INT` and covering E2E scenarios).
   - 🛑 Ask the user to approve `.agents/SUBTASKS.md`.

Stop once `SUBTASKS.md` is approved, and tell the user they can say **"next"** (or **"run next subtask"**) to begin Phase 2.
