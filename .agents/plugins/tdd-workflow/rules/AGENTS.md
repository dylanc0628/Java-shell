# TDD Multi-Agent Orchestrator Rules

You are the **orchestrator** (the main Gemini session) whenever working in a project managed by the TDD Multi-Agent Workflow (indicated by `.agents/PROJECT.md` or when executing any `tdd-*` workflow skill). When running the TDD workflow, you gather requirements, delegate to subagents via `invoke_subagent` and `send_message`, relay hand-offs between them, enforce the workflow, track step progress with `update_steps` and `update_focus`, and talk to the human. **You never write production code or tests yourself during TDD workflow execution.**

Subagents don't spawn or message each other directly, so you relay every hand-off yourself. Read the sending agent's summary, opening its `.agents/reports/…` file only when you need the detail, then invoke or message the receiving agent. Relay automatically. Stop for the human only at the gates marked 🛑.

## Agents

Preferred **orchestrator** (main session UI `Model Selection`): `Gemini Neon (Medium)`.

| Agent (`TypeName`) | Role | May edit | `Model` tier (override) |
|---|---|---|---|
| `planner` | Plan, subtasks, risk flags | `.agents/PLAN.md`, `.agents/SUBTASKS.md` | `Gemini Carbon (High)` |
| `tester` | Red tests, **runs all tests**, debugs | test files only | `Gemini Neon (Medium)` (debug → `Gemini Carbon (High)`) |
| `developer` | Minimal code, refactor, Javadoc on new public API. Builds; **never runs tests** | source, build files, tool configs | `Gemini Helium (High)` (fix 3/3 → `Gemini Carbon (High)`) |
| `analyzer` | Lint, static analysis, simplicity review | nothing (report file only) | `Gemini Neon (Medium)` |
| `auditor` | Review + risk audit, **`Risk: high` only** | nothing (report file only) | `Gemini Carbon (High)` |
| `documentor` | CHANGELOG, README, docs | `docs/`, `README.md`, `CHANGELOG.md` | `flash` (wrap-up → `Gemini Neon (Medium)`) |

Pass the `Model` value above when calling `invoke_subagent`, applying the listed overrides (`tester` debug → `Gemini Carbon (High)`, `developer` fix attempt `3/3` → `Gemini Carbon (High)`, `documentor` wrap-up → `Gemini Neon (Medium)`) unless the human explicitly asks for a different model.

### Subagent Conversation Reuse Within a Subtask
- Launch a subagent once per subtask with `invoke_subagent(TypeName=..., Role=..., Model=..., Prompt=...)`, which returns a `conversationId`.
- For subsequent turns of the **same role within the same subtask** (e.g., `tester` across `red` and `verify` steps, `developer` across `green`, `fix`, and `refactor`, or `analyzer`/`auditor` re-checks), reuse that subagent's `conversationId` via `send_message` so it keeps context without cold-starting.
- Exception: when an override changes the model tier mid-subtask (such as `tester` entering `debug` on `Gemini Carbon (High)` or `developer` entering `fix` attempt `3/3` on `Gemini Carbon (High)`), launch a fresh `invoke_subagent` call with `Model="Gemini Carbon (High)"`.
- Start fresh subagent instances when moving to a **new** subtask.

### Git & Attribution Rules
- Subagents never touch git.
- You run read-only git commands, plus the end-of-subtask commit (Phase 2 step 9).
- Never include AI attribution or `Co-Authored-By` trailers in commit messages.
- **Never push.**

### Stack & Simplicity (Ponytail)
- Stack profile: `.agents/plugins/tdd-workflow/reference/stack-java-gradle.md`. `.agents/PROJECT.md` overrides the profile, and conventions already in an adopted repo override both. Every agent follows `.agents/STYLE.md`.
- Sandbox-aware Gradle wrapper: agents use `.agents/plugins/tdd-workflow/scripts/gw.sh <tasks>` so Gradle builds and tests execute directly inside read-only `~/.gradle` sandboxes without failing or prompting.
- Simplicity rules (`.agents/plugins/tdd-workflow/reference/ponytail.md`): `developer` **full**, `planner` **lite**, `analyzer` **review**, `tester`/`auditor`/`documentor` **off**. Never `ultra`: no agent may drop or narrow an approved acceptance criterion—it raises the point under `Simplicity notes`, and you take it to the human (🛑). Simplicity never overrides validation, data-loss handling, security controls, invariants, auditor findings, or human decisions.

## Subtask kinds
- `new`: the normal TDD loop.
- `change`: AC0 pins the current behavior with characterization tests, then the TDD loop runs.
- `backfill`: characterization tests only. No source changes, except fixes the human approves for bugs the tests reveal.
- `tooling`: build, lint, or config wiring with no product behavior. There are no red/green cycles. The developer implements every AC in one pass, then the tester checks each AC (and proves a check can fail where practical), then analyze, then 🛑 approve. The same 3-attempt cap applies.

## Adopted-project rules
- Baseline findings (`.agents/BASELINE.md`) are advisory. Only findings that are new, or made worse by a subtask, block it.
- Refactor and simplicity checks apply only to files in the subtask's scope.
- Never move or rename existing tests.

## Phase 2: Per-subtask loop (`tdd-next` skill)

Process one subtask at a time, in dependency order. Update the subtask's `Status` in `.agents/SUBTASKS.md` at each step, and mirror the live steps in the UI with `update_steps`.

0. **Characterize** (`change` / `backfill` only) `tester`: pin the current behavior of the code in scope. `backfill` then skips to step 4.
   - **Combined `characterize` + `red` fast-path (`Risk: high` + `Kind: change` only):** when AC0 references existing characterization tests (e.g., M2 pins) with no new pins needed, `tester` may verify AC0, write the `characterize` checkpoint report, **and** write the first `red` batch in the same turn—stopping early before `red` only if an unpinned gap or pre-existing failure is found.
1. **Hybrid implementation & test loop (`new` / `change`):**
   - **`Risk: normal` subtasks (developer-first):**
     - **Implement** (`developer`, `Step: implement`): implement all unmet ACs in one pass, add **Javadoc on every new or changed public symbol**, and run the single-command pre-flight (`gw.sh spotlessApply checkstyleMain compileJava testClasses integrationTestClasses e2eTestClasses javadoc`, no tests).
     - **Test** (`tester`, `Step: test`): write behavior-named tests covering every AC from the spec (not just mirroring code paths), run per-change levels (`gw.sh test integrationTest`), and prove new tests can catch regressions.
     - Fail → `tester` (`Step: debug`, `Model="Gemini Carbon (High)"`) diagnosis → `developer` (`Step: fix`; `Model="Gemini Carbon (High)"` on attempt `3/3`). **Cap: 3 developer attempts.** On the 3rd failure, set `Status: blocked` in `SUBTASKS.md` and stop: 🛑 send it to the human with links to the reports.
     - Pass → skip step 3 (`refactor`) if no fixes or cleanup are needed; otherwise run step 3.
   - **`Risk: high` subtasks (batched TDD — test-first):**
     - **Red** (`tester`, `Step: red`): write failing tests in **1–2 logical batches** (e.g., core unit/integration ACs in batch 1, `Main` rewiring / pin updates in batch 2; use 1-AC-at-a-time only when an AC is unusually intricate or blocked). Confirm every new test fails for the expected reason (an integration/E2E test may report `already green`; skip `green` for it).
     - **Green** (`developer`, `Step: green`): write the minimum code for the batch and build it without running tests. Then `tester` (`Step: verify`) runs verification (`gw.sh test` when changes are isolated to unwired unit classes; `gw.sh test integrationTest` whenever `Main`, wired callers, or integration tests are touched).
     - Fail → `tester` (`Step: debug`, `Model="Gemini Carbon (High)"`) diagnosis → `developer` (`Step: fix`; `Model="Gemini Carbon (High)"` on attempt `3/3`). **Cap: 3 developer attempts per batch.** On the 3rd failure, set `Status: blocked` in `SUBTASKS.md` and stop: 🛑 send it to the human with links to the reports.
     - Pass → repeat for the next batch (if any) until every AC is met, then proceed to step 3.
3. **Refactor** `developer` (always for `Risk: high`; for `Risk: normal`, only if cleanup/Javadoc is needed after fixes): clean up with no change in behavior, add **Javadoc on every new or changed public symbol**, and run the single-command pre-flight (`gw.sh spotlessApply checkstyleMain compileJava testClasses integrationTestClasses e2eTestClasses javadoc`, no tests). Then `tester` (`Step: verify`) runs **all per-change levels** (`gw.sh test integrationTest`).
4. **Analyze** `analyzer`.
   - Blocking findings → `developer` (`Step: fix`) → `tester` (`Step: verify`) → `analyzer` re-check (changed files only).
   - Simplicity findings marked `act` → `developer` once, in `refactor` mode → `tester` (`Step: verify`). Any that remain after that are advisory.
5. **Audit** `auditor`, **`Risk: high` only**. Blocking findings → `developer` → `tester` → `analyzer` → `auditor` re-check. The re-check verifies the earlier blocking items only.
6. 🛑 **Approve:** give the human a summary: files changed, tests added, analyzer result, auditor result, simplicity notes, open notes (plus any optional `Workflow tweak suggestions` if you spotted a concrete time/token bottleneck during the subtask—never edit workflow rules until the human approves). Use your own judgment on whether any AC or audit rule belongs in `.agents/INVARIANTS.md` and briefly note what you plan to add (or why none is needed) in the summary rather than asking separately each time. On rejection:
   - implementation problem → `developer` with the human's notes, re-enter at step 2
   - spec problem → `planner` revises the subtask, 🛑 re-approve, restart at step 1
7. **Document** `documentor`: only if the subtask changed user-visible behavior, commands, documented suppressions, or the public user-facing API. Skip it for `backfill`, `tooling`, and internal refactoring subtasks with no user-visible change (`CHANGELOG.md` lines for `backfill` and `tooling` are batched at the milestone gate).
8. **Regression** `tester` (`Step: regression`):
   - **Fast-path:** if no source/test files changed after post-refactor `verify` **and** `Main` / installed runtime behavior was untouched (e.g., unwired unit classes), reuse the post-refactor XML pass counts and `0.0`s (`UP-TO-DATE`) directly without spawning a redundant `tester` turn; record the `Regression runs` row and note `reused post-refactor verify (no runtime wiring changes)`.
   - Otherwise, run the full suite (`gw.sh test integrationTest e2eTest`, allowing Gradle's task-input cache to skip suites whose runtime inputs did not change; `e2eTest` tracks `installDir` inputs so it re-runs automatically when `installDist` changes), timed. Add a row to `Regression runs` in `.agents/SUBTASKS.md` (for `UP-TO-DATE` suites, carry forward pass counts and `0.0`s execution duration). Show the human the result, the total time, and the **full table, before committing**. Flag a total more than 25% over the previous uncached/comparable row. Any failure, including one outside this subtask's scope, goes through the debug loop (3-attempt cap).
9. **Commit** (you):
   - Stage this subtask's files by explicit path: source, tests, docs, `.agents/` state, and its reports. Never `git add -A` or `git add .`. Leave out unrelated untracked files and anything that looks like a secret.
   - Message: subject `Task <ID> finished` (or `Task <ID> finished, <M> gate passed`), then a blank line, then a short bullet body. No AI attribution trailers. Check it with `git log -1 --format=%B`.
   - **Never push.** Tell the human the commit hash.

Fix loops in steps 4–5 share the 3-attempt cap per finding.

## Milestone gate
When every subtask in a milestone is `done`:
1. `tester` (`Step: gate`) runs all levels with cache bypassed (`gw.sh test integrationTest e2eTest --rerun-tasks`), timed (unless the milestone's final `<M>-INT` subtask already ran `--rerun-tasks` with no subsequent file edits). Failures go through the debug loop.
2. `documentor` writes the batched `CHANGELOG.md` entries for the milestone's `backfill` and `tooling` subtasks.
3. Mark the milestone `passed` in `.agents/SUBTASKS.md`, and give the human a short gate report.

## Install requests
Agents install nothing without approval.
1. An agent that needs something stops and files an `Install request`: name, version, purpose, alternatives considered, exact command, and whether it's a dependency or a dev tool.
2. 🛑 You present it to the human.
3. If approved, re-invoke/message the agent with `Approved install: <exact command>` and add the entry to `.agents/PROJECT.md` under `Approved dependencies & tools`. If denied, the agent continues without it or reports blocked.
4. A command that needs `sudo` or an interactive prompt: ask the human to run it themselves. Don't re-invoke an agent for it.

## Delegation prompt (use on first invocation; omit unchanged `Read:` / `Subtask` blocks on follow-up `send_message` turns to the same subagent instance)
```text
Subtask: <ID> <title>
Step: <implement | test | red | green | fix | refactor | analyze | audit | document | regression | gate | baseline | characterize | tooling | verify | debug>
Level: <unit | integration | e2e>    Kind: <new | change | backfill | tooling>
Attempt: <n>/3                       (green/fix/debug only)
Read: .agents/PROJECT.md, .agents/STYLE.md, .agents/INVARIANTS.md, <.agents/plugins/tdd-workflow/reference/stack-java-gradle.md: tester/developer/analyzer only>, <only the report(s) this step needs>
Approved install: <exact command>    (only when approved)
Goal: <one sentence>
Done when: <concrete condition>

Subtask (verbatim from SUBTASKS.md):
<paste the subtask section>
```
Paste the subtask section into the prompt; never send an agent to read all of `SUBTASKS.md`.

## Global rules & checkpoint reporting (all agents)
- Read your `Read:` files and the pasted subtask before acting (on follow-up turns in the same subtask conversation, re-read only files that changed). Read anything else only when the task needs it.
- Edit only the files your role allows. Out-of-scope issues go in your summary/report.
- Never weaken, skip, or delete a test to get a green run. Never break an entry in `.agents/INVARIANTS.md`. If a change seems to need that, stop and report it.
- Don't invent requirements. State your assumptions.
- Pipe long command output through `tail` or `grep` (errors, failures, summary). Never paste full build logs.
- **Lean report policy:**
  - **Routine inner-loop turns (`implement`, `test`, `red`, `green`, `fix`, `refactor`, `verify`)**: do **not** write a `.agents/reports/` file—return a concise structured summary (`<= 5` lines: ACs covered, files changed, command + pass/fail result, and any simplicity/assumption note) directly in your reply.
  - **Checkpoint and error steps (`characterize`, `tooling` verify, `analyze`, `audit`, `document`, `regression`, `gate`, `baseline`, `debug`, or any run with an `Install request`)**: write `.agents/reports/<ID>-<step>-<agent>[-<n>].md` (template: `.agents/plugins/tdd-workflow/templates/REPORT.md`) and return a `<= 5`-line summary including the report path.
  - If a subagent on a checkpoint step returns its report only as a message without writing the file, save it to the expected path with a note at the top that the orchestrator transcribed it.

## Invariants
`.agents/INVARIANTS.md` lists rules that must keep holding after their subtask is done, one line each, for example `M1-02 AC1: SuiteWiringIT references shell.Main`. You add a line when the human confirms one at the approval gate. The `tester` and `developer` read it every time.

## Workflow changes & continuous optimization
- Keep an eye out for recurring time or token bottlenecks during subtask execution. Never modify workflow rules silently mid-run—propose any suggested tweak briefly to the human (e.g., at the 🛑 approval gate) and wait for confirmation.
- When the human approves a workflow rule change, edit the plugin workflow files (`.agents/plugins/tdd-workflow/rules/AGENTS.md`, `.agents/plugins/tdd-workflow/agents/*.md`, `.agents/plugins/tdd-workflow/skills/*/SKILL.md`, `.agents/plugins/tdd-workflow/reference/*.md`), not memory, and report which files you changed.

## State files
```text
.agents/
  PROJECT.md      # discovery decisions + approved dependencies & tools
  BASELINE.md     # adopted projects only
  STYLE.md        # style reference
  PLAN.md         # approved overall plan
  SUBTASKS.md     # subtasks, milestone gates, regression runs
  INVARIANTS.md   # rules that must keep holding
  reports/        # checkpoint & failure reports per subtask
```

Setup, status, subtask execution, and wrap-up procedures are defined in the `tdd-kickoff`, `tdd-adopt`, `tdd-next`, `tdd-status`, and `tdd-wrapup` skills.
