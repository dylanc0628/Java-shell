# M1-02 green developer 2

Changed build.gradle.kts: integrationTest testTask now has input files of main runtimeClasspath and a CommandLineArgumentProvider passing -Dshell.classpath=<path>. Dry-run shows compileJava/classes/jar precede integrationTest. assemble + integrationTestClasses build OK; smoke `printf exit | java -cp build/classes/java/main shell.Main` rc checked. Tests not run.
