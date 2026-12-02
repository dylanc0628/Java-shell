# M1-E1 red tester-2: already green (AC2, both tests)

Level: e2e. Criterion: AC2. File: src/e2eTest/java/shell/SmokeE2ETest.java (launcher unchanged; the timeout overload already existed).

Tests added:
1. `launcher_childEnvironment_containsOnlyJavaHomePathAndHome`: runs `env` through the shell, asserts the variable names are exactly JAVA_HOME, PATH, HOME. Names PWD, OLDPWD, SHLVL, `_` are ignored (documented in `SH_INJECTED`): a POSIX sh may add them when starting `env`; the launcher does not set them. The start script and JVM add nothing else.
2. `launcher_shellThatNeverExits_failsWithClearMessageWithinBoundedTime`: helper script `hang` (`exec sleep 5`) in a temp bin dir, 2s launcher timeout; asserts AssertionError with message containing "did not exit within", and wall time under 15s. @Timeout(60).

Result: `./gradlew e2eTest spotlessCheck checkstyleE2eTest` BUILD SUCCESSFUL (3 e2e tests pass, Spotless, Checkstyle, -Werror compile clean). Already green because the launcher already implements AC2.

Fail proof (then restored, re-run green):
- Dropped "HOME" from the expected set: env test failed.
- Changed expected message text: timeout test failed.
- Replaced the hang script with `exit 0`: timeout test failed (no AssertionError).

AC status: AC1 and AC2 both covered; all M1-E1 acceptance criteria are met. No source changes needed. No suspected bugs. The `sleep 5` orphan may outlive the test by a few seconds; harmless.
