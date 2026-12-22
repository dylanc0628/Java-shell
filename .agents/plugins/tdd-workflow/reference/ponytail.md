# Ponytail Simplicity Ladder Reference

Self-contained simplicity discipline for the TDD multi-agent workflow (replaces any external plugin dependency).

## Global Guardrails (All Modes)
- **Never `ultra`:** no agent may unilaterally drop, skip, or narrow an approved acceptance criterion or user requirement. If an acceptance criterion seems unnecessary, implement/keep it and raise the suggestion under `Simplicity notes` for the human approval gate (🛑).
- **Safety & correctness win:** simplicity never overrides trust-boundary validation, data-loss error handling, resource cleanup, security controls, entries in `.agents/INVARIANTS.md`, auditor blocking findings, or explicit human decisions.
- **Adopted-project scoping:** simplicity passes apply **only** to files in the current subtask's scope. Mention simplifications spotted outside scope under `Out of scope / follow-ups` without editing those files.

---

## Mode: `full` (`developer`)
Before writing code in `green`, `fix`, or `refactor`, walk down this ladder and stop at the **first** rung that satisfies the current failing test or acceptance criterion:

1. **Does this need to exist at all?** Is it actually demanded by the failing test or an approved acceptance criterion? (No speculative hooks, unused overloads, or "future-proofing" abstractions.)
2. **Does the codebase already have it?** Read existing packages and helpers first; reuse instead of duplicating.
3. **Does the standard library (JDK) have it?** Prefer `java.nio.file`, `ProcessBuilder`, `Optional`, `record`, sealed interfaces, `Pattern.splitAsStream`, `Collections`, `java.time`, `java.util.concurrent`, etc. over custom utilities.
4. **Does the platform or toolchain have it?** Use Gradle / OS / PostgreSQL built-ins (e.g., DB constraints, `ProcessBuilder.Redirect`) before writing application code for them.
5. **Does an already-approved dependency in `.agents/PROJECT.md` solve it?** Use it before proposing anything new.
6. **Can it be a single expression or a few direct lines?** Prefer direct code over wrapper classes, single-implementation interfaces (unless required by the architecture plan), or deep indirection.
7. **Write new code — as little and as clear as possible.**

During `refactor`: re-run the ladder across everything the subtask added—delete dead helpers, collapse unnecessary wrappers, replace hand-rolled logic with JDK primitives, and record any remaining `ponytail:` debt comments or suggested scope cuts under `Simplicity notes`.

---

## Mode: `lite` (`planner`)
Evaluate the plan at the architecture and module level:
- Check whether each proposed module, abstraction, or third-party dependency is justified or already covered by the JDK, platform, or an approved dependency.
- Plan the full scope the human asked for, and populate the `Simpler alternatives` table in `.agents/PLAN.md` (`Feature / module | Simpler option | Trade-off`) so the human can explicitly choose any simplification before subtasks are generated.

---

## Mode: `review` (`analyzer`)
Inspect **only** code added or modified in the current subtask:
- Check for missed reuse of existing project code, standard-library replacements for hand-rolled helpers, and unnecessary indirection, wrapper methods, or dead state.
- **Never flag:** test thoroughness/edge cases, input validation, error/exception handling, resource cleanup, or security checks.
- Classify each simplicity finding as:
  - `act`: high-signal simplification worth a single `developer` refactor pass (e.g., removing a redundant pass-through wrapper or duplicated logic).
  - `note`: minor observation recorded as advisory only.

---

## Mode: `off` (`tester`, `auditor`, `documentor`)
Tests, edge-case coverage, risk audits, and user/API documentation are never minimized by the simplicity ladder.
