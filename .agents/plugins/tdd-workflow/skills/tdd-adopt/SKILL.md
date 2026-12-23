---
name: tdd-adopt
description: >-
  Adopts an existing, in-progress Java + Gradle repository into the TDD Multi-Agent Workflow by inspecting existing conventions, capturing a test and static-analysis baseline, and planning remaining work. Use when the user asks to adopt an existing repo into the TDD workflow (including "adopt" or "/adopt").
---

# TDD Workflow: Adopt Existing Project

Apply this procedure to bring an existing repository under the TDD Multi-Agent Workflow, incorporating any project goal specified in the user's request.

## Phase 0A: Inspect & Baseline (Orchestrator + `tester` + `analyzer`)
1. Create `.agents/` and `.agents/reports/` if missing, and create `.agents/INVARIANTS.md` containing `# Invariants` if it doesn't exist yet.
2. **Inspect** the repository read-only yourself: build scripts, formatter and lint configs, test source sets and tags, `README`, docs config, CI config, package/module layout, and `git log --oneline -30`.
   - If the repository isn't plain Java (or doesn't target Gradle, with PostgreSQL if a DB is present), stop and confirm with the user before proceeding.
   - Existing repository conventions win over `.agents/plugins/tdd-workflow/reference/stack-java-gradle.md`. Record what exists; don't "fix" it during adoption. Use the stack profile only to fill gaps.
   - Map test levels onto the existing layout (folders, tags, naming like `*IT.java`, `*E2ETest.java`). Never move or rename existing tests.
   - Pre-fill `.agents/PROJECT.md` and `.agents/STYLE.md` (`Mode: adopted`) from `.agents/plugins/tdd-workflow/templates/`.
3. Ask the user **only** about genuine gaps and conflicts, in batches of **4 questions or fewer** via `ask_question` (with `(Recommended)` on the first option).
   - 🛑 Ask the user to approve `.agents/PROJECT.md` and `.agents/STYLE.md`.
4. **Baseline:**
   - Invoke `tester` (`Step: baseline`, `Model="Gemini Neon (Medium)"`) to build and run every existing test level without changing code.
   - Invoke `analyzer` (`Mode: baseline`, `Model="Gemini Neon (Medium)"`) to run a full-project static-analysis pass.
   - Ensure both summaries are recorded in `.agents/BASELINE.md` and present a concise summary to the user. Pre-existing failures are not fixed automatically; the `planner` proposes subtasks or "leave" decisions for them.

## Phase 1: Inventory & Planning (`planner` subagent)
5. Invoke `planner` (`Model="Gemini Carbon (High)"`, Mode D: inventory) to write `.agents/PLAN.md` covering current module status, backfill candidates, pre-existing defects, and milestones for remaining work.
   - 🛑 Present `.agents/PLAN.md` for human approval, confirming which modules receive characterization backfill tests.
6. Once `PLAN.md` is approved, invoke `planner` (`Model="Gemini Carbon (High)"`, Mode B) to write `.agents/SUBTASKS.md` (with `Kind`, `Type`, acceptance criteria, `Risk`, `<M>-INT` integration subtasks, and E2E subtasks).
   - 🛑 Ask the user to approve `.agents/SUBTASKS.md`.

Stop once `SUBTASKS.md` is approved, and tell the user they can say **"next"** (or **"run next subtask"**) to begin Phase 2.
