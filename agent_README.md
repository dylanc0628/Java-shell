# TDD Multi-Agent Framework: Plain Java + Gradle + PostgreSQL

Role-separated subagents, skills, rules, and command safety hooks for building projects through strict red/green/refactor TDD, with a human approval gate at every phase.

## Gemini / Antigravity Layout (Primary)
Packaged as a native Antigravity workspace plugin at `.agents/plugins/tdd-workflow/` (can also be copied to `~/.gemini/config/plugins/tdd-workflow/` for global use across repositories):
```text
.agents/plugins/tdd-workflow/
  plugin.json          Plugin manifest
  rules/AGENTS.md      Always-on orchestrator rules
  agents/              planner, tester, developer, analyzer, auditor, documentor
  skills/              tdd-kickoff, tdd-adopt, tdd-next, tdd-status, tdd-wrapup
  hooks.json           PreToolUse guardrails (scripts/pre-tool-guard.sh)
  reference/           stack-java-gradle.md, ponytail.md
  templates/           PROJECT, PLAN, SUBTASKS, STYLE, REPORT, BASELINE
```

## Use (Gemini / Antigravity)
Invoke the workflow skills naturally in chat:
- `"Kick off a new TDD project: <description>"` (`tdd-kickoff`)
- `"Adopt this project into the TDD workflow: <goal>"` (`tdd-adopt`)
- `"Run the next TDD subtask"` or `"Resume M3-02"` (`tdd-next`)
- `"Show TDD status"` (`tdd-status`)
- `"Run TDD wrap-up"` (`tdd-wrapup`)

## Flow
```text
Discovery ─► 🛑 PROJECT.md & STYLE.md            (new: tdd-kickoff)
Inspect ─► 🛑 PROJECT.md & STYLE.md ─► baseline  (existing: tdd-adopt)
planner ─► 🛑 PLAN.md ─► 🛑 SUBTASKS.md
Per subtask (tdd-next):
  tester(red) ⇄ developer(green)   ×N until AC met   (3 failed attempts → 🛑 human)
  developer(refactor) ─► tester(verify)
  analyzer ─► auditor (Risk: high only)              findings → developer → tester
  🛑 approve ─► documentor ─► tester(regression) ─► orchestrator commit
End of milestone: integration subtask, then the milestone gate (all levels, E2E included)
Wrap-up: clean full tests, full analysis, final docs
```

## Notes
- The main Gemini session acts as orchestrator (`rules/AGENTS.md`), relaying hand-offs via `invoke_subagent` and reusing each role's conversation within a subtask via `send_message`.
- Subagents never touch git. The orchestrator commits at the end of each subtask after human approval and green regression, without AI attribution trailers, and never pushes (`git push` is hard-denied by `hooks.json`).
- Installing tools or adding dependencies requires human approval: the agent files an install request, the orchestrator asks you, and `hooks.json` (`PreToolUse`) prompts on package-manager and destructive DB/Docker commands.
- Only `tester` runs tests. `developer` builds (`./gradlew assemble testClasses integrationTestClasses e2eTestClasses`) without running tests.
- Simplicity ladder (`reference/ponytail.md`): `developer` runs `full` mode, `planner` runs `lite` mode, and `analyzer` runs `review` mode—inlined with no external plugin dependency.
- Gemini model routing: `planner` and `auditor` (plus `tester` debug and `developer` fix 3/3) run on `pro`; `tester` and `developer` (plus `documentor` at wrap-up) run on `inherit`; `analyzer` and per-subtask `documentor` run on `flash`.
- Project state lives in `.agents/` (`PROJECT.md`, `BASELINE.md`, `STYLE.md`, `PLAN.md`, `SUBTASKS.md`, `INVARIANTS.md`, `reports/`).
