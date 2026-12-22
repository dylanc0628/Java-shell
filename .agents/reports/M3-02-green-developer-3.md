# M3-02 green developer, attempt 3/3 (actually attempt 1/3 of this prompt)

Changed `src/main/java/shell/PathResolver.java`: the guard in `find` is now `pathValue == null || pathValue.isEmpty()` and returns `Optional.empty()`. Empty entries inside a non-empty PATH are untouched, so `":/x"` still resolves against `/`. `Main` is not rewired.

Build: `./gradlew compileJava compileTestJava` succeeded. No tests were run.

Simplicity notes: none.
