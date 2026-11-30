# M1-01 red - tester report

Criterion: AC1 (shell.Main.tokenize("echo hi") returns [echo, hi]). Level: unit.
Test: /home/dylanchilders/src/Java-shell/src/test/java/shell/MainTokenizeSmokeTest.java (JUnit 5 + AssertJ), `tokenize_splitsSimpleCommandIntoWords`.
Call shape: `public static List<String> tokenize(String)` in src/Main.java (package `src`), so `Main.tokenize(...)` from package `shell` matches once the class is moved.
State: no ./gradlew, no build files created. Red = does not compile: package/class shell.Main absent (and JUnit/AssertJ not on classpath; no Gradle build).
Verified with javac (scratch only): errors "package org.junit.jupiter.api does not exist", "package org.assertj.core.api does not exist", "cannot find symbol Main".
