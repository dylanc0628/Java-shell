---
name: tdd-wrapup
description: >-
  Runs Phase 3 final verification, full-project static analysis, and complete documentation pass once every subtask in .agents/SUBTASKS.md is done and every milestone gate has passed. Use when the user asks to wrap up the TDD project or types "wrapup" / "/wrapup".
---

# TDD Workflow: Phase 3 Wrap-up

1. Read `.agents/SUBTASKS.md` and verify that **every** subtask has `Status: done` and **every** milestone gate has `passed`.
   - If anything is still `pending`, in-flight, or `blocked`, list the outstanding items clearly and **stop**.

## Phase 3 Execution
Track progress with `update_steps` across the three final passes:
1. **Clean Full-Suite Gate (`tester`, `Step: gate`, `Model="Gemini Neon (Medium)"`):** run `.agents/plugins/tdd-workflow/scripts/gw.sh clean` followed by all test levels (`.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest --rerun-tasks`), timed.
2. **Full-Project Analysis (`analyzer`, `Model="Gemini Neon (Medium)"`):** run formatting, Checkstyle, Error Prone / compile checks, Javadoc, and simplicity/style review across the entire repository.
3. **Final Documentation (`documentor`, `Model="Gemini Neon (Medium)"`):** verify and finalize `README.md`, `docs/architecture.md`, and `docs/usage.md` (with examples verified against actual tests and runnable commands).

Route any failure in steps 1–3 through the normal fix loop (`developer` → `tester` → `analyzer`, 3-attempt cap, stopping at 🛑 if blocked).

Finish by presenting a concise final report to the human: per-level pass counts and durations, `analyzer` verdict, and clickable links to all created/updated documentation files.
