# M3-02 red tester (4)
Level: integration (red) + unit (coverage). Kind: change.

## 1. Red (fails now)
Test: `PathLookupIT.lookup_emptyPathValueWithRelativeSlashName_typeReportsNotFound` (`PATH=""`, `type bin/sh` -> expects `"$ bin/sh: not found\n$ "`).
Covers: AC3/AC4 human decision (whole PATH "" finds nothing).
Failure (right reason: Main resolves "" against `/`):
```
expected: "$ bin/sh: not found\n$ "
 but was: "$ bin/sh is /bin/sh\n$ "
```
Integration run: 67 tests, 1 failed (this one). Passes once Main uses PathResolver.

## 2. Coverage (PathResolverTest, all pass now; 40 unit tests green)
- find_directoryNamedLikeCommandInEarlierDir_isSkipped (AC2)
- find_nonExecutableFileInEarlierDir_isSkippedAndLaterExecutableFound (AC2)
- find_nothingMatches_returnsEmpty (AC2: non-exec file, directory, missing name)
- find_emptyEntryInNonEmptyPath_resolvesAgainstFilesystemRoot (AC4; `":"+dir`, `bin/sh` -> `/bin/sh`)
- find_nameContainingSlash_isJoinedToPathDir (AC4; `/bin/sh` under root/bin/sh)
- find_absoluteNameNotUnderAnyPathDir_returnsEmpty (AC4; `/bin:/usr/bin`, `/bin/sh` -> empty)

Fail-proof: temporarily flipped all six expectations (wrong expected path / isPresent instead of isEmpty); all 6 failed, then restored; unit run green after restore. (First mutation attempts failed to compile because of errorprone UnusedVariable, not counted.)

## Notes
- Suspected bugs: none new (slash-name joining remains the M4-06 suspected bug, pinned as before).
- No existing test weakened; no source touched.
- AC5/AC6 still need developer rewiring of Main; AC2/AC4 now covered.
