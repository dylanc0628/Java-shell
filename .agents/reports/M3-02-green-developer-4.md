# M3-02 green developer 4 (Attempt 1/3 of this step)
Changed src/main/java/shell/Main.java: `findPath` body now `new PathResolver(System.getenv("PATH")).find(command).map(Object::toString).orElse(null)`. Old lookup code, its TODO and its StringSplitter suppression were removed from Main. Callers (type, external exec) unchanged; path string is Path.toString(), not normalized (AC5).
Suppression: `@SuppressWarnings("StringSplitter")` now lives only on `PathResolver.find`; left for refactor (AC6). `File` import in Main still used (cd).
Build: `./gradlew compileJava compileTestJava compileIntegrationTestJava` succeeded. No tests run.
Simplicity notes: kept the `findPath` wrapper to avoid touching callers; refactor may inline it.
