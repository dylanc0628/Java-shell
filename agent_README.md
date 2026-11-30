# TDD Multi-Agent Framework: Plain Java + Gradle + PostgreSQL

Markdown-defined subagents and rules for building projects through strict red/green/refactor TDD, with a human approval gate at every phase.

## Install
Copy into your project root:
```
CLAUDE.md
.claude/agents/      planner, tester, developer, analyzer, auditor, documentor
.claude/commands/    kickoff, adopt, next, status, wrapup
.claude/reference/   stack-java-gradle (Plain Java + Gradle + PostgreSQL)
.claude/templates/   PROJECT, PLAN, SUBTASKS, STYLE, REPORT, BASELINE
.claude/settings.json
```
If the project already has a `CLAUDE.md` or `.claude/settings.json`, merge these into them instead of overwriting.

## Use
```
/kickoff a C++17 graph library with BFS/DFS and Dijkstra   # new project
/adopt add a priority queue and a trie                     # existing project
/next          # repeat once per subtask; stops for your approval
/status
/wrapup
```

## Flow
```
Discovery ─► 🛑 PROJECT.md            (new: /kickoff)
Inspect ─► 🛑 PROJECT.md ─► baseline  (existing: /adopt)
Planner ─► 🛑 PLAN.md ─► 🛑 SUBTASKS.md
Per subtask:
  tester(red) ⇄ developer(green)   ×N until AC met   (3 failed attempts → 🛑 human)
  developer(refactor) ─► tester(verify)
  analyzer ─► auditor (Risk: high only)              findings → developer → tester
  🛑 approve ─► documentor ─► done
End of milestone: integration subtask, then the milestone gate (all levels, E2E included)
Wrap-up: full tests, full analysis, final docs
```

## Notes
- Subagents can't invoke each other. The orchestrator (main session) relays every hand-off automatically.
- Agents never touch git. Commit at the approval gates yourself. `settings.json` turns off Claude's commit/PR attribution and asks before `git commit` or `git push`.
- Installing tools or adding dependencies needs your approval: the agent files an install request, the orchestrator asks you, and then `settings.json` prompts once more for the exact command. To skip that second prompt, remove the package-manager rules from `permissions.ask`.
- Only the tester runs tests. The developer just builds and runs the code.
- Test levels: unit tests drive every subtask; each milestone ends with an integration subtask and a gate that runs all levels; E2E subtasks cover the scenarios in `PLAN.md`. Which levels are enabled, and their commands, is set in `PROJECT.md`.
- `.agents/STYLE.md` (filled in during `/kickoff`) is the style reference every agent follows.
- Ponytail: the developer runs the full simplicity ladder, the planner suggests simpler options (lite), and the analyzer reports simplicity findings. Tester, auditor, and documentor have it off. `ultra` is never used, and approved requirements are never cut without you. This requires the Ponytail plugin (`DietrichGebert/ponytail`).
- Models and effort: each agent's defaults are in its frontmatter (`model`, `effort`); the per-step overrides are in the "Models and effort" section of `CLAUDE.md`. Run the main session on Opus at high effort.
- State lives in `.agents/`: commit it if you want the audit trail, or gitignore `.agents/reports/`.
