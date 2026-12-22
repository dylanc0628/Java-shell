# M3-02 green developer, attempt 2/3

Changed `/home/dylanchilders/src/Java-shell/src/main/java/shell/PathResolver.java`: `find` now returns `Optional.empty()` when `pathValue` is `null`. Before, it threw an NPE. Nothing else changed, and the empty-string PATH case is untouched.

Build: `./gradlew compileJava compileTestJava` succeeded. I didn't run tests.

Simplicity notes: none. Install requests: none. Out of scope: none.
