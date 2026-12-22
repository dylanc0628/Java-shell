# TDD Multi-Agent Workflow Plugin (Gemini / Antigravity)

Native Gemini / Antigravity plugin implementing strict red/green/refactor TDD with role-separated subagents and human approval gates for plain Java + Gradle (+ optional PostgreSQL) projects.

## Layout
```text
.agents/plugins/tdd-workflow/
├── plugin.json                       # Plugin manifest (enabled by default)
├── hooks.json                        # PreToolUse command guardrails on run_command
├── scripts/pre-tool-guard.sh         # Prompts on git commit / installs / DB drop; denies git push
├── rules/AGENTS.md                   # Always-on orchestrator rules
├── agents/                           # planner, tester, developer, analyzer, auditor, documentor
├── skills/                           # tdd-kickoff, tdd-adopt, tdd-next, tdd-status, tdd-wrapup
├── reference/                        # stack-java-gradle.md, ponytail.md
└── templates/                        # PROJECT, PLAN, SUBTASKS, STYLE, REPORT, BASELINE
```

To share with a repository, commit `.agents/plugins/tdd-workflow/` into the repo. To install globally across all workspaces on your machine instead, copy or move `tdd-workflow/` to `~/.gemini/config/plugins/tdd-workflow/`.

## Usage Prompts
- **New project (`tdd-kickoff`):** *"Kick off a new TDD project: <short description>"*
- **Existing project (`tdd-adopt`):** *"Adopt this repo into the TDD workflow: <next goal>"*
- **Next / resume subtask (`tdd-next`):** *"Run the next TDD subtask"* (or *"Resume M3-02"*)
- **Progress (`tdd-status`):** *"Show TDD status"*
- **Final pass (`tdd-wrapup`):** *"Run TDD wrap-up"*

## Flow
```text
Discovery ─► 🛑 PROJECT.md & STYLE.md                   (new: tdd-kickoff)
Inspect ─► 🛑 PROJECT.md & STYLE.md ─► baseline         (existing: tdd-adopt)
planner ─► 🛑 PLAN.md ─► 🛑 SUBTASKS.md
Per subtask (tdd-next):
  tester(characterize: change/backfill)
  tester(red) ⇄ developer(green) ─► tester(verify)  ×N  (3 failed attempts → 🛑 human)
  developer(refactor + Javadoc) ─► tester(verify)
  analyzer ─► auditor (Risk: high only)                 findings → developer → tester
  🛑 approve ─► documentor ─► tester(regression) ─► orchestrator commit
End of milestone: <M>-INT subtask, then milestone gate (all levels, E2E included)
Wrap-up (tdd-wrapup): clean full tests, full analysis, final docs
```

## Key Design Notes
- **Role separation at the tool layer:** `planner` has no shell tool (`run_command` omitted); `analyzer` and `auditor` have `edit_file` omitted so they cannot mutate existing source or test files; only `tester` runs tests; `developer` compiles (`assemble testClasses ...`) without running tests.
- **Per-subtask subagent persistence:** Within a single subtask, the orchestrator reuses each role's subagent conversation via `send_message` so context is preserved across AC1..ACn without cold-starting every cycle.
- **Self-contained simplicity ladder:** `reference/ponytail.md` inlines the `full` (`developer`), `lite` (`planner`), and `review` (`analyzer`) simplicity rules with no external plugin required.
- **Mutable project state:** Lives in `.agents/` (`PROJECT.md`, `BASELINE.md`, `STYLE.md`, `PLAN.md`, `SUBTASKS.md`, `INVARIANTS.md`, and `.agents/reports/`), cleanly separated from `.agents/plugins/tdd-workflow/`.
