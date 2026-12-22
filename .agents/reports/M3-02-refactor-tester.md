# M3-02 refactor tester report
Result: PASS (`./gradlew test integrationTest`)
- unit: 43 pass, 0 fail, 0 skipped
- integration: 67 pass, 0 fail, 0 skipped

## Split-semantics coverage (Pattern.splitAsStream vs String.split)
| Case | Test |
|---|---|
| leading empty (":" + dir) | find_emptyEntryInNonEmptyPath_resolvesAgainstFilesystemRoot (existing) |
| middle empty (a::b) | find_emptyEntryBetweenDirs_resolvesAgainstFilesystemRoot (added) |
| trailing empty (dir:, dir::) discarded | find_trailingEmptyEntries_areDiscardedLikeStringSplit (added) |
| only separators (":", "::") no entries | find_pathOfOnlySeparators_hasNoEntries (added) |
Added tests passed immediately (splitAsStream matches String.split, incl. dropping trailing empties). Proved they can fail by flipping expectations (4 failed), then restored; re-run green.
No source changes. Only PathResolverTest.java edited.
