# M3-02 red (tester)
Criterion: AC1 (first executable regular file in PATH order, absolute Path). Level: unit.
Test: `src/test/java/shell/PathResolverTest.java` `find_commandInTwoPathDirs_returnsAbsolutePathFromFirstDir` (@TempDir, two dirs both containing executable `tool`).

## Failure (compile error, expected: class missing)
```
PathResolverTest.java:34: error: cannot find symbol
  Optional<Path> found = new PathResolver(pathValue).find("tool");
  symbol: class PathResolver   location: class PathResolverTest
```
## Expected API (package `shell`)
- `PathResolver(String pathValue)` (value may be null later, AC3)
- `Optional<Path> find(String command)`, result absolute.
## Notes for developer
Replicate `new File(dir, cmd).getAbsolutePath()` semantics (per characterize report): empty PATH entries resolve against `/` for `bin/sh`-style names; do not normalize; avoid `Path.resolve` for empty dir/absolute cmd.
Install requests: none.
