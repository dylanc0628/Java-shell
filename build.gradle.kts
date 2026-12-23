plugins {
    application
    checkstyle
    `jvm-test-suite`
    alias(libs.plugins.spotless)
    alias(libs.plugins.errorprone)
}

spotless {
    java {
        palantirJavaFormat(libs.versions.palantir.java.format.get())
    }
}

checkstyle {
    toolVersion = libs.versions.checkstyle.get()
    maxWarnings = 0
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    errorprone(libs.errorprone.core)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.assertj.core)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

application {
    mainClass = "shell.Main"
    applicationName = "java-shell"
}

tasks.test {
    useJUnitPlatform()
}

tasks.check {
    dependsOn(testing.suites.named("integrationTest"), testing.suites.named("e2eTest"))
}

testing {
    suites {
        register<JvmTestSuite>("integrationTest") {
            useJUnitJupiter()
            dependencies {
                implementation(project())
                implementation(platform(libs.junit.bom))
                implementation(libs.assertj.core)
                runtimeOnly(libs.junit.platform.launcher)
            }
            targets.configureEach {
                testTask {
                    val mainRuntime = files(
                        sourceSets.main.map { it.runtimeClasspath }
                    )
                    inputs.files(mainRuntime).withPropertyName("shellClasspath")
                    jvmArgumentProviders.add(
                        CommandLineArgumentProvider {
                            listOf("-Dshell.classpath=" + mainRuntime.asPath)
                        }
                    )
                }
            }
        }
        register<JvmTestSuite>("e2eTest") {
            useJUnitJupiter()
            dependencies {
                implementation(platform(libs.junit.bom))
                implementation(libs.assertj.core)
                runtimeOnly(libs.junit.platform.launcher)
            }
            targets.configureEach {
                testTask {
                    val installDir = tasks.installDist.map { it.destinationDir }
                    dependsOn(tasks.installDist)
                    inputs.dir(installDir).withPropertyName("shellInstallDir")
                    shouldRunAfter(tasks.test, testing.suites.named("integrationTest"))
                    jvmArgumentProviders.add(
                        CommandLineArgumentProvider {
                            listOf("-Dshell.installDir=" + installDir.get().absolutePath)
                        }
                    )
                }
            }
        }
    }
}
