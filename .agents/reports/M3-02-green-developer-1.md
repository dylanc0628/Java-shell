# M3-02 green developer, Attempt 1/3

Added `src/main/java/shell/PathResolver.java`: `PathResolver(String pathValue)`, `Optional<Path> find(String)`.
Logic copied from `Main.findPath`: split on `File.pathSeparator`, `new File(dir, cmd)`, `isFile() && canExecute()`, returns `Path.of(file.getAbsolutePath())` (no normalize, no Path.resolve). `@SuppressWarnings("StringSplitter")` kept to preserve pinned split semantics.
`Main` not rewired.

Build: `./gradlew compileJava compileTestJava` succeeded. Tests not run.

Simplicity notes: Main.findPath now duplicates this logic until rewiring (next step). Null PATH handling stays in Main.
