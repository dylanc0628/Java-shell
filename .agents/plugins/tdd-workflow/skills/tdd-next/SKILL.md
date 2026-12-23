---
name: tdd-next
description: >-
  Executes or resumes the Phase 2 TDD multi-agent loop for the current in-flight subtask, the next ready subtask, or a user-specified subtask ID in .agents/SUBTASKS.md. Use when the user asks to run the next subtask, continue/resume/approve a subtask, or types "next" / "/next [<ID>]".
---

# TDD Workflow: Next / Resume Subtask

Run or resume Phase 2 from `.agents/plugins/tdd-workflow/rules/AGENTS.md` for one subtask.

## 1. Select or Resume the Target Subtask
1. Check if `.agents/HANDOFF.md` exists and read `.agents/SUBTASKS.md` (Index + target subtask section).
2. Determine the target subtask:
   - If the user named a specific `<ID>` (e.g., `M3-03`), use that subtask (verifying its `Depends on` subtasks are `done`).
   - Otherwise, check whether any subtask is **already in flight** (`Status` is not `pending`, `done`, or `blocked`). If one is in flight, **resume that subtask at its current step** rather than starting a new `pending` one.
   - Otherwise, pick the first subtask in `.agents/SUBTASKS.md` whose `Status` is `pending` and whose `Depends on` entries are all `done`.
3. Initialize `update_steps` with the applicable checklist for this subtask's `Kind` and `Risk`, and keep `update_focus` + `.agents/SUBTASKS.md`'s `Status` updated at phase transitions.

## 2. Run the Automated Pre-Approval Loop
Follow `.agents/plugins/tdd-workflow/rules/AGENTS.md`, reusing each role's subagent conversation within this subtask via `send_message` (except when escalating `Model` to `"Gemini Carbon (High)"` for `debug` or `fix` attempt `3/3`):

- **`Kind: new` or `Kind: change` (Hybrid model):**
  1. `characterize` (`Kind: change` only) → `tester` (`Model="Gemini Neon (Medium)"`) pins AC0 current behavior (writes checkpoint report). On `Risk: high` when AC0 is already pinned by existing tests with no new pins needed, `tester` may verify AC0, write the characterize report, **and** write the first `red` batch in the same turn (stopping early only if an unpinned gap or failure is found).
  2. Implementation & testing:
     - **`Risk: normal` (developer-first):** `developer` (`Step: implement`, `Model="Gemini Helium (High)"`) implements all unmet ACs in one pass with Javadoc and runs the single-command pre-flight (`spotlessApply checkstyleMain compileJava ... javadoc`, no tests) → `tester` (`Step: test`, `Model="Gemini Neon (Medium)"`) writes spec-based tests for all ACs and runs `gw.sh test integrationTest`. Skip step 3 (`refactor`) if no fixes or cleanup are needed.
     - **`Risk: high` (batched TDD — test-first):** `tester` (`Step: red`) writes failing tests in **1–2 logical batches** (e.g., core unit/integration ACs first, `Main` rewiring / pin updates second) → `developer` (`Step: green`) implements each batch → `tester` (`Step: verify`) verifies.
     - Routine `implement`, `test`, `red`, `green`, `fix`, `refactor`, and `verify` turns use concise `<= 5`-line chat hand-offs without writing `.agents/reports/` files.
     - On test/verification failure: `tester` (`Step: debug`, `Model="Gemini Carbon (High)"`, writes debug report) → `developer` (`Step: fix`; `Model="Gemini Carbon (High)"` on attempt `3/3`). Enforce the **3-attempt cap**.
  3. `refactor` (always for `Risk: high`; for `Risk: normal`, only if cleanup/Javadoc is needed after fixes): `developer` cleans up, adds Javadoc on new/changed public API, and runs the single-command `spotlessApply checkstyleMain compileJava ... javadoc` pre-flight → `tester` (`Step: verify`) runs full per-change levels (`gw.sh test integrationTest`).
  4. `analyze` (`analyzer`, `Model="Gemini Neon (Medium)"`, writes checkpoint report): route blocking findings through `developer` → `tester` → `analyzer` re-check; route `act` simplicity items once through `developer` (`refactor`) → `tester`.
  5. `audit` (`auditor`, `Model="Gemini Carbon (High)"`, **`Risk: high` only**, writes checkpoint report): route blocking findings through `developer` → `tester` → `analyzer` → `auditor` re-check.
- **`Kind: backfill`:**
  1. `characterize` (`tester`) → `analyze` (`analyzer`) → `audit` (`auditor`, `Risk: high` only).
- **`Kind: tooling`:**
  1. `tooling` (`developer` implements all ACs in one pass) → `tooling` (`tester` verifies each AC) → `analyze` (`analyzer`).

Relay between subagents automatically without pausing. **Stop for the human (🛑) only when:**
- Reaching the **Approval Gate** (`Status: awaiting-approval` / `approval`),
- Hitting the **3-attempt cap** (`Status: blocked`),
- A subagent files an **Install request**, or
- Two subagents have a spec/finding disagreement or human decision prompt requiring user input.

## 3. At the 🛑 Approval Gate
Present a concise approval summary with clickable links:
- Files changed and tests added
- `analyzer` verdict and `auditor` verdict (if `Risk: high`)
- Simplicity notes and open/advisory notes
- Optional **Workflow tweak suggestions** (if you observed any time/token bottleneck during this subtask; wait for human confirmation before changing workflow files)
- Note any invariant you plan to add to `.agents/INVARIANTS.md` (using your own judgment, or noting none is needed).

## 4. Post-Approval Wrap of the Subtask (Once Human Approves)
1. Append any selected invariants to `.agents/INVARIANTS.md` (and apply any workflow tweaks the human explicitly approved).
2. **Document** (`documentor`, `Model="flash"`): run **only** if the subtask changed user-visible behavior, CLI/build commands, documented suppressions, or user-facing public API (skip for `backfill`, `tooling`, and internal refactoring subtasks with no user-visible change).
3. **Timed Regression** (`tester`, `Step: regression`): if no source/test files changed since post-refactor `verify` **and** `Main`/installed runtime behavior was untouched, reuse the post-refactor XML pass counts directly without spawning another `tester` turn. Otherwise, run `.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest` (Gradle input cache active; `--rerun-tasks` is reserved for milestone gates and wrap-up), timed. Append the row to `Regression runs` in `.agents/SUBTASKS.md`, mark the subtask `done`, and show the user the result, total wall-clock time, and the **full `Regression runs` table before committing** (flagging >25% regressions over comparable rows).
4. **Milestone Gate** (if this completes every subtask in the milestone): run `tester` (`Step: gate`, `gw.sh test integrationTest e2eTest --rerun-tasks`, timed), run `documentor` for batched `backfill`/`tooling` CHANGELOG entries, and mark the milestone `passed` in `.agents/SUBTASKS.md`.
5. **Commit** (Orchestrator): stage **only** this subtask's files by explicit path (never `git add -A` or `git add .`; exclude unrelated untracked files), commit with `Task <ID> finished` (or `Task <ID> finished, <M> gate passed`) + blank line + short bullet body (no AI attribution trailers), verify with `git log -1 --format=%B`, **never push**, mark all `update_steps` items `done`, and report the commit hash.
