# plan · plan (Mode D) · planner · attempt 1

**Result:** DONE

## Did
- Read PROJECT.md, STYLE.md, the stack profile, BASELINE.md, both baseline reports, `src/Main.java`, `.gitignore`, and the PLAN template.
- Wrote `.agents/PLAN.md` (Mode D, inventory). It has 6 existing logical modules with their test status (all untested) and known issues, the pre-existing defects mapped to fixes, 6 milestones (M1 Gradle/move, M2 backfill, M3 split, M4 robustness + stderr, M5 redirection, M6 pipelines), integration points per milestone, 9 E2E scenarios (E1-E9), simpler alternatives, proposed dependencies (all install requests at M1 time), risks, and 7 open questions.

## Files changed
- `.agents/PLAN.md`: created (Status: draft)

## Commands run
```
none (read-only inspection with Read/Glob)
```

## Findings / diagnosis
- Backfill proposal: all five code modules (REPL loop, tokenizer, findPath, builtins, external execution). M3 moves every line of `Main.java`, so anything left unpinned would be refactored without tests. The REPL loop is added to the four the human listed.
- `.gitignore` ignores `*.jar`, which would hide `gradle/wrapper/gradle-wrapper.jar`. M1 has to add an exception plus `build/` and `.gradle/`.
- Error Prone / `-Werror` will probably reject existing code in M1 (`DefaultCharset` on `Scanner(System.in)`, `StringSplitter` on `split`). Fixing `split` can change `PATH` behavior, so the plan proposes narrow suppressions until M3 (Open question 2).
- M1 can't satisfy AC0 with automated tests because none can run before Gradle exists. Proposed: the baseline smoke transcript plus the E1 smoke test (Open question 1).
- Process-level characterization (builtins, findPath, external execution) is planned in `integrationTest` through a subprocess harness, so it runs per change during M3/M4. E2E only runs at the gate (Open question 3).
- `findPath` reads `System.getenv` directly, so backfill can't unit-test it without a source change. It is pinned through the subprocess with a controlled `PATH`.

## Simplicity notes (Ponytail)
- Ladder rung used: JDK first. Redirection uses `ProcessBuilder.Redirect.to/appendTo` (no copy threads). External-only pipelines use `ProcessBuilder.startPipeline`. No new runtime dependencies after M1.
- Removed / reused instead of written: one `BUILTIN_NAMES` set replaces the duplicated builtin list.
- Requirements I think are unnecessary (built anyway): none dropped. Smaller options are listed under `Simpler alternatives`: lambda builtins, deferring Parser/Executor to M5, whitespace-only operators, restricting builtin positions in pipelines, buffering builtin output, inlining the version catalog, skipping Checkstyle.

## Assumptions
- JUnit means JUnit 5 (Jupiter), as PROJECT.md says. If the latest stable is a newer major, the install request will say so.
- The Foojay toolchain resolver is not needed, because the installed JDK 25 should be auto-detected.
- Behavior details for M4-M6 are written as recommendations or assumptions (bash semantics) in Open questions 4-6, not as decisions.

## Install request (if any; you stop here until it's approved)
- None from the planner. M1 will need separate requests for: the Gradle wrapper 9.8.0, JUnit 5 + AssertJ, Spotless + palantir, Error Prone plugin + core, and the Checkstyle tool version.

## Out of scope / follow-ups
- Exit status (`exit N`, external exit codes) is left as a non-goal unless the human adds it (Open question 7).

## Hand-off
Next: orchestrator. Show PLAN.md to the human (🛑). Get decisions on the backfill set and Open questions 1-7, then run Mode B (subtasks).
