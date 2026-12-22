---
name: tdd-status
description: >-
  Displays concise project progress from .agents/SUBTASKS.md (and .agents/HANDOFF.md if present), including subtask status table, milestone gates, current/blocked subtasks, and next ready work. Use when the user asks for TDD status, project progress, or types "status" / "/status".
---

# TDD Workflow: Project Status

Read `.agents/SUBTASKS.md` (and `.agents/HANDOFF.md` if it exists) without modifying any files, and display a concise report covering:

1. **Subtask Summary / Index:** compact table or milestone-grouped summary of `ID | Title | Type | Risk | Status` (if there are many completed subtasks, summarize `done` milestones compactly and show the active milestone + upcoming subtasks in full).
2. **Milestone Gates:** table of each milestone's gate status and per-level pass counts.
3. **Current / In-Flight Subtask:** any subtask not in `pending`/`done` (plus handoff notes from `.agents/HANDOFF.md` if present) and its exact current step.
4. **Blocked Subtasks (if any):** ID and root reason from its latest report in `.agents/reports/`.
5. **What Comes Next:** the immediate action needed (e.g., human approval on an in-flight subtask, or the next ready `pending` subtask ID whose dependencies are all `done`).
