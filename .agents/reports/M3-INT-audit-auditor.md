# M3-INT · audit · auditor · attempt 1

**Result:** PASS

## Did
- Audited `src/integrationTest/java/shell/ShellWiringIT.java` against M3-INT AC1–AC5, risk scope (in-process `Shell` wiring, `cwd` propagation, `ShellState` `PATH` isolation, builtin precedence over `PATH`, `exit` halting), and `.agents/INVARIANTS.md`.
- Verified real component wiring (`Shell`, `ShellState`, `Io`, `Executor`, `Builtins`), `@Timeout(30)` on all tests, `@TempDir` + `toRealPath()` usage, stream cleanup, and absence of host `PATH`/`HOME` leakage.
- Verified M2 characterization integration tests remain intact (`TokenizerTest` holds tokenizer cases) and 0 `TODO(M3)` suppressions remain in `src/main`.

## Files changed
- none

## Commands
```
find src -type f | sort && (grep -rn "TODO(M3)" src/main || echo "0 matches")  →  0 matches
grep -rn "TODO(M3)" config build.gradle.kts src  →  0 matches
```

## Findings / diagnosis
| ID | Severity | Location | Issue | Fix |
|---|---|---|---|---|
| A1 | advisory | `src/integrationTest/java/shell/ShellWiringIT.java:83` | `startsWith("$ " + name + " is a shell builtin\n")` checks `type <name>` output without checking subsequent builtin dispatch output in `result.out()`. | Assert expected full `result.out()` per builtin (or `.doesNotContain("not found", "failed to execute")`). |
| A2 | advisory | `src/integrationTest/java/shell/ShellWiringIT.java:120` | `startsWith`/`endsWith` on `result.out()` would permit unexpected intermediate lines between `type helper` and trailing prompts. | Assert `assertThat(result.out()).isEqualTo("$ helper is " + expectedHelper + "\n$ $ ")`. |
