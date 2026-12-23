# Invariants

Rules that must keep holding after their subtask is done, one per line, for example `M1-02 AC1: SuiteWiringIT references shell.Main`. The orchestrator adds a line when the human confirms one at the approval gate.

- M3-02 AC3: An unset (`null`) or empty (`""`) `PATH` value finds nothing and never searches `/` or the working directory.
- M3-02 AC1/AC4: `PathResolver` skips any candidate whose path cannot be represented as a `java.nio.file.Path` without throwing, and continues searching remaining `PATH` entries.
- M3-02 AC5: `PathResolver` returns the matched absolute path without normalizing `.` or `..` segments or resolving symlinks.
- M3-06 AC3: `TypeCommand` checks `Builtins.BUILTIN_NAMES` with no second hardcoded list of builtin names.
- M3-08 AC8/AC9: `Executor` resolves non-builtin commands once via `PathResolver` using `ShellState`'s `PATH` and starts that exact absolute path string as the program (`argv[0]`/`$0`), with no second lookup by name or via `System.getenv("PATH")`, and no fallthrough on start failure.
