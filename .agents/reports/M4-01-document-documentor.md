# M4-01 · document · documentor · attempt 1

**Result:** DONE

## Did
- Added a `### Fixed` entry under `## Unreleased` in `CHANGELOG.md` documenting that empty and whitespace-only input lines in `shell.Shell` now re-prompt cleanly instead of crashing with `IndexOutOfBoundsException`, while quoted empty words such as `''` still dispatch to the executor.
- Removed the stale `Empty line` claim from `### Known issues` in `CHANGELOG.md` and updated the `baseline-smoke.sh` note in `README.md` to reflect that empty lines now re-prompt cleanly.
- Verified `shell.Shell` Javadoc against `Shell.java`, `ShellTest.java`, and `ReplIT.java`.

## Files changed
- `CHANGELOG.md`: added `### Fixed` entry under `## Unreleased`; removed `Empty line` from `### Known issues`
- `README.md`: updated `baseline-smoke.sh` note to reflect that empty lines no longer crash

## Commands
```
(none — documentation update only; verified against Shell.java, ShellTest.java, ReplIT.java)
```
