# M3-02 · document · documentor · attempt 2

**Result:** PASS

## Did
- Verified the M3-02 `CHANGELOG.md` entry (`Unreleased` > `Changed`) against `src/main/java/shell/PathResolver.java`, `src/main/java/shell/Main.java`, `src/test/java/shell/PathResolverTest.java`, and `src/integrationTest/java/shell/PathLookupIT.java`; no changes needed.
- Removed the stale `Main.tokenize` Checkstyle suppression sentence in `README.md` (`Lint (Checkstyle)` section) so it matches the codebase and the earlier `Suppression convention` section.
- Verified active `@SuppressWarnings` annotations across `src/` (`DefaultCharset` in `Main.java:15` and `UnusedVariable` in `MainProcessIT.java:27`; no `checkstyle:` suppressions).
- Checked `PathResolver` Javadoc against the implementation, tests, and `M3-02-audit-auditor-3.md`; both remaining Javadoc advisories (R1, R2) are still present and are reported below without editing `.java` files.

## Files changed
- `README.md`: updated lines 172–173 under `Lint (Checkstyle)` to state "There are currently no Checkstyle suppressions." instead of claiming `Main.tokenize` has the only Checkstyle suppression.

## Commands
```
grep -rn "SuppressWarnings\|checkstyle:" src/ config/ ; ls -la docs/ 2>&1 || true  →  only Main.java:15 (DefaultCharset) and MainProcessIT.java:27 (UnusedVariable); no docs/ directory
grep -rn "tokenize\|findPath\|StringSplitter\|NeedBraces\|MultipleVariableDeclarations" README.md CHANGELOG.md  →  no stale Main.tokenize or Main.findPath suppression claims in README.md
```

## Findings / diagnosis
- **R1 (advisory, `src/main/java/shell/PathResolver.java:62-64` — `developer`):** `find(String command)` Javadoc `@throws NullPointerException` says "if `command` is `null` and the `PATH` value is non-empty". For separator-only `PATH` values (`":"`, `"::"`), `SEPARATOR.splitAsStream(pathValue)` produces 0 entries (pinned by `PathResolverTest.find_pathOfOnlySeparators_hasNoEntries`), so `new File(dir, command)` is never called and `find(null)` returns `Optional.empty()`. Suggested fix: reword to "...and the `PATH` value has at least one entry" (or note `command` must be non-null).
- **R2 (advisory, `src/integrationTest/java/shell/PathLookupIT.java:21-24` — `tester`/`developer`):** Class Javadoc states that "a candidate whose name the path encoding cannot represent is skipped, so the search continues" is pinned "here". `PathLookupIT` tests one `PATH` directory, so it pins only the skip; continuation is pinned in `PathResolverTest.find_unrepresentableDirEntry_isSkippedAndLaterEntryIsFound`. Suggested fix: clarify that search continuation is pinned in `PathResolverTest`.
