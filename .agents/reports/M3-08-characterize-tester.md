# M3-08 · characterize · tester · attempt 1

**Result:** PASS

## Did
- Verified AC0: existing M2-03 (`BuiltinsIT`), M2-05 (`PathLookupIT`), and M2-06 (`ExternalCommandIT`) suites pass unchanged against current `Main`.
- Added 5 process-level characterization tests (`@Tag("suspected-bug")`, `// characterization: suspected bug`) in `PathLookupIT` pinning all 5 `type`-vs-execution divergence cases of AC0b (`(i)`–`(v)`), each writing distinct marker files via POSIX `/bin/sh` builtin redirection.
- Proved all 5 new tests can fail by temporarily inverting their marker assertions (5/5 failed with `AssertionError`), then restored them and re-verified the full `test` and `integrationTest` suites.

## Files changed
- `src/integrationTest/java/shell/PathLookupIT.java`: added 5 `@Tag("suspected-bug")` divergence characterization tests (`lookup_emptyEntryDivergence_typeFindsLaterDirButExecRunsStartDir`, `lookup_relativeEntryAfterCdDivergence_typeKeepsStartDirButExecUsesNewCwd`, `lookup_badInterpreterInEarlierDirDivergence_typeReportsFirstButExecFallsThrough`, `lookup_slashNameDivergence_typeJoinsPathDirButExecRunsStartDirDecoy`, `lookup_unrepresentablePathEntryDivergence_typeSkipsEntryButExecRunsIt`).

## Commands
```
.agents/plugins/tdd-workflow/scripts/gw.sh integrationTest --tests 'shell.PathLookupIT.*Divergence*' (inverted)  →  5 tests completed, 5 failed (AssertionError)
.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest  →  BUILD SUCCESSFUL (94 unit passed, 74 integration passed, 0 failed, 0 skipped)
```

## Findings / diagnosis
Observed current `Main` behavior for AC0b (all 5 matched the JDK-source expectations):
- **(i) empty entry (`PATH=":<d2>"`)**: `type tool` prints `<d2>/tool`; `tool` executes the start-dir copy (`start.marker` created, `d2.marker` absent).
- **(ii) relative entry after `cd` (`PATH="rel"`)**: `type tool` prints `<S_real>/rel/tool` before and after `cd other`; after `cd other`, `tool` executes `S/other/rel/tool` (`other-rel.marker` created, `start-rel.marker` absent).
- **(iii) start failure falls through (`PATH="<d1>:<d2>"`, `<d1>/tool` has `#!/nonexistent/interp`)**: observed `type tool` prints `<d1>/tool`; `tool` falls through to `<d2>/tool` (`d2.marker` created), prints no `failed to execute`, stderr empty, exit 0.
- **(iv) slash name (`PATH="<p>"`, `<p>/bin/tool` and `<start>/bin/tool`)**: observed `type bin/tool` prints `<p>/bin/tool`; `bin/tool` executes `<start>/bin/tool` (`start-dir.marker` created, `path-dir.marker` absent).
- **(v) Linux-only unrepresentable `PATH` entry (`PATH="<T>/dé:<T>/d2"`)**: observed `type tool` skips `dé` and prints `<T>/d2/tool`; `tool` executes `<T>/dé/tool` (`de.marker` created, `d2.marker` absent).
