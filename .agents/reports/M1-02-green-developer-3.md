# M1-02 green developer 3 (Attempt 1/3)
Changed build.gradle.kts: registered `e2eTest` JvmTestSuite (Jupiter, AssertJ, launcher); test task dependsOn installDist and gets `-Dshell.installDir=<installDist destinationDir>` via CommandLineArgumentProvider.
Verified: `./gradlew assemble e2eTestClasses` OK; `e2eTest --dry-run` lists installDist before e2eTest. Tests not run.
Not done: check wiring / shouldRunAfter.
