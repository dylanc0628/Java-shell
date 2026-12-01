# M1-04 green developer: Install request only (not a counted attempt)

No files were edited, apart from this report. Versions come from the Gradle Plugin Portal and Maven Central `maven-metadata.xml`. Nothing was downloaded or added.

## Install request
- Name: Error Prone Gradle plugin `net.ltgt.errorprone`, version 5.2.0 (latest release on the Plugin Portal; artifact `net.ltgt.gradle:gradle-errorprone-plugin`)
- Name: Error Prone checks `com.google.errorprone:error_prone_core`, version 2.53.0 (latest release on Maven Central)
- Purpose: run Error Prone as a javac plugin on every compile, and fail the build on warnings (`-Xlint:all -Werror`), as M1-04 requires.
- Type: dev tool only. `error_prone_core` goes on the `errorprone` configuration (annotation processor path), not on the runtime or test classpath.
- Alternatives considered:
  - Ladder rungs 2-5: the codebase, the stdlib and the Gradle toolchain have no Error Prone. javac's `-Xlint:all -Werror` is built in, but it is only half of the subtask, and the other half is Error Prone.
  - Invoking Error Prone by hand with raw `-Xplugin:ErrorProne` and a manual processor path: this is more build code than the plugin and has the same dependency.
  - SpotBugs or PMD: the subtask names Error Prone.

## Exact changes I would make
`gradle/libs.versions.toml`:
```
[versions]
errorprone = "2.53.0"
errorprone-plugin = "5.2.0"

[libraries]
errorprone-core = { module = "com.google.errorprone:error_prone_core", version.ref = "errorprone" }

[plugins]
errorprone = { id = "net.ltgt.errorprone", version.ref = "errorprone-plugin" }
```

`build.gradle.kts`:
```
plugins {
    application
    `jvm-test-suite`
    alias(libs.plugins.spotless)
    alias(libs.plugins.errorprone)
}

dependencies {
    errorprone(libs.errorprone.core)
    // existing entries unchanged
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}
```
- `tasks.withType<JavaCompile>` covers main, test, integrationTest and e2eTest. The plugin adds the `errorprone` configuration for every source set, and `errorprone(...)` also covers `errorprone` for test source sets through the plugin's `testErrorprone` extension from the same configuration, so no separate test entries are expected.
- Build command stays `./gradlew assemble testClasses integrationTestClasses e2eTestClasses` (no tests run). Error Prone runs during `compileJava` and the other compile tasks.

## JVM flags for JDK 25
- Error Prone 2.53.0 runs on JDK 17 or later. It needs access to `jdk.compiler` internals. Error Prone's docs list these flags for JDK 16+ when javac runs in the Gradle daemon JVM:
  `--add-exports=jdk.compiler/com.sun.tools.javac.{api,file,main,model,parser,processing,tree,util,code,comp}=ALL-UNNAMED` and `--add-opens=jdk.compiler/com.sun.tools.javac.{code,comp}=ALL-UNNAMED`
- Here the toolchain is JDK 25 and the plugin 5.x forks the compiler or runs it from the toolchain. I expect the plugin to need no extra flags because the plugin 5.x line handles toolchain compilers. I could not verify this without running a build.
- If the first build fails with `IllegalAccessError` on `com.sun.tools.javac...`, the fix is to add the flags above, either:
  - `options.isFork = true` plus `options.forkOptions.jvmArgs!!.addAll(listOf("--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED", ...))` in the `withType<JavaCompile>` block, or
  - the same flags in `org.gradle.jvmargs` in `gradle.properties` if the compiler runs in the daemon.
  I would add these only if the build shows the error, and I would list them in the next report.

## Compatibility notes
- Gradle 9.8.0: plugin 5.x targets current Gradle (8.x and 9.x). Not run; the build will confirm.
- JDK 25: Error Prone 2.53.0 is a late-2026 release and should parse Java 25 syntax. Not run.
- `-Xlint:all -Werror` plus Error Prone may flag existing code (`M1-04-characterize-tester.md` pins current behavior). I expect to fix findings in source. I would avoid `@SuppressWarnings` or disabling checks unless unavoidable, and I would report each one.
- Spotless is unaffected. If `-Werror` trips on JDK 25 `[processing]` or `[this-escape]` lint noise, I will report it before suppressing anything.
- Approved command to record in PROJECT.md: add the two versions and the catalog entries above. No package-manager install is needed. Gradle resolves both from the Plugin Portal and Maven Central on the next build.

## Simplicity notes
None. This is the minimal wiring: two catalog entries plus one plugin, one dependency and one compiler-args block.
