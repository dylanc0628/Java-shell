# Stack Profile: Plain Java (Gradle) + PostgreSQL

Defaults used by discovery, `tdd-adopt` inspection, and every agent when `PROJECT.md` is silent. `PROJECT.md` and `STYLE.md` always win. In an adopted project, the conventions already in the repo win over these.

"Plain" means no application framework (no Spring, Quarkus, Micronaut, or Guice) unless `PROJECT.md` approves one. A library, a CLI, or a small service built on the JDK.

---

## Java / Gradle

| Area | Default |
|---|---|
| Detect | `build.gradle(.kts)`, `settings.gradle(.kts)`, `gradlew`, `src/main/java`; no `org.springframework.boot` plugin |
| Java version | Set with a toolchain: `java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }` (21 or 25 LTS, as `PROJECT.md` says). Never rely on whatever JDK is on the PATH. |
| Gradle | Always the wrapper (`./gradlew`, or `.agents/plugins/tdd-workflow/scripts/gw.sh` inside a read-only `~/.gradle` sandbox), never an unpinned system `gradle`. Kotlin DSL (`build.gradle.kts`) by default; keep Groovy if the repo uses it. Dependencies and plugins live in the version catalog `gradle/libs.versions.toml`. |
| Plugins | `java-library` (library) or `application` (CLI/service); `jvm-test-suite` for the test levels |
| Build, no tests (developer) | `.agents/plugins/tdd-workflow/scripts/gw.sh assemble testClasses integrationTestClasses e2eTestClasses`: compiles main and every test source set **without running** anything. At the end of `refactor`, bundle formatting and doc checks into one call: `.agents/plugins/tdd-workflow/scripts/gw.sh spotlessApply checkstyleMain compileJava testClasses integrationTestClasses e2eTestClasses javadoc`. **Never** run `build`, `check`, or `test`, because they run the tests. For an `application`, `installDist` and running `build/install/<name>/bin/<name> --help` is an allowed smoke check if it needs no external services. |
| Test levels | Separate source sets via the JVM Test Suite plugin: `src/test/java` (unit, task `test`), `src/integrationTest/java` (task `integrationTest`), `src/e2eTest/java` (task `e2eTest`). Each suite uses JUnit 5 (`useJUnitJupiter()`). Wire `check` to depend on all three so CI gets everything. |
| Test runner (tester only) | Intermediate `green` verify on unwired unit classes: `.agents/plugins/tdd-workflow/scripts/gw.sh test`. Post-`refactor` and wired per-change verify: `.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest`. End-of-subtask regression: `.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest` (uses Gradle's input tracking). Milestone gate and wrap-up: `.agents/plugins/tdd-workflow/scripts/gw.sh test integrationTest e2eTest --rerun-tasks` (`--rerun-tasks` bypasses the up-to-date cache across all suites; do not use `--rerun`, which applies only to the last task named). Reports: `build/reports/tests/<suite>/index.html`. |
| Unit | JUnit 5 + AssertJ. Mockito only for collaborators at the unit's boundary. `@ParameterizedTest` (`@CsvSource`, `@MethodSource`) for input tables; `@Nested` classes to group behaviors; `@TempDir` for files. |
| Integration | Several real classes together (e.g. parser + repository + service); real file system via `@TempDir`; real Postgres via Testcontainers (see below). |
| E2E | Application: `./gradlew installDist`, then run the start script with `ProcessBuilder` in a temp directory; assert stdout, stderr, exit code, and files written. Service: start it on a free port and call it with `java.net.http.HttpClient`. Library: a consumer build in `e2e/consumer/` that uses the library through a composite build (`includeBuild("../..")`) or `publishToMavenLocal`, then compiles and runs. |
| Extra checks at gate | JaCoCo coverage (`jacocoTestReport`, covering all suites); JMH benchmarks (`me.champeau.jmh` plugin) for performance claims; PIT mutation testing (`info.solidsoft.pitest`) optional |
| Lint / static | Error Prone (`net.ltgt.errorprone`; NullAway optional), Checkstyle, PMD, SpotBugs, and `options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))`. Run the individual tasks (`./gradlew checkstyleMain pmdMain spotbugsMain compileJava`), **never `check`**, which runs tests. |
| Format | Spotless with google-java-format (or palantir): `./gradlew spotlessCheck` |
| Docs | Javadoc on every public type and member (`@param`, `@return`, `@throws`); `package-info.java` per package; `./gradlew javadoc` with `-Xdoclint:all` must pass with no warnings. `module-info.java` if the project uses JPMS. |
| Extra high-risk triggers | concurrency (`ExecutorService`, `CompletableFuture`, virtual threads, `synchronized`, shared mutable state); deserialization (`ObjectInputStream`, polymorphic Jackson types); XML parsing (XXE); reflection and JNI; file/network I/O and path handling from input; resource handling (anything `AutoCloseable` must use try-with-resources); the public API of a library; `equals`/`hashCode`/`compareTo` contracts on types used in collections |
| Install notes | Every new dependency or plugin (a version catalog entry) needs an install request, as does a Gradle wrapper upgrade (`./gradlew wrapper --gradle-version …`). Testcontainers needs Docker. |
| Simplicity note | The JDK covers a lot: collections and streams, `record`, sealed interfaces with `switch` pattern matching, `Optional`, `java.time`, `java.nio.file`, `java.net.http.HttpClient`, `java.util.concurrent`. Prefer records over Lombok, and plain constructor injection over a DI framework. Add Guava/Apache Commons only for something the JDK really lacks. |

---

## PostgreSQL (plain Java)

| Area | Default |
|---|---|
| Detect | `org.postgresql:postgresql` in the version catalog/build file; `src/main/resources/db/migration/`; `docker-compose.yml` with a `postgres` service |
| Access | Plain JDBC with `PreparedStatement` only, through a **HikariCP** pool. jOOQ or JDBI only if `PROJECT.md` approves them. Every `Connection`, `PreparedStatement`, and `ResultSet` in try-with-resources. One transaction per unit of work (`setAutoCommit(false)`, then commit or roll back). |
| Migrations | **Flyway**: `V<n>__description.sql` in `src/main/resources/db/migration`, applied at startup with the Flyway API (`Flyway.configure().dataSource(ds).load().migrate()`) or the `org.flywaydb.flyway` Gradle plugin for local use. |
| Config | The JDBC URL, user, and password from environment variables (e.g. `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD`); never hard-coded, never committed. |
| Local DB | `docker compose up -d postgres` with the `postgres:<version>` image matching production (17+ by default). |
| Integration tests | Testcontainers `PostgreSQLContainer` (`org.testcontainers:postgresql`) as a `static @Container` in the `integrationTest` suite; run Flyway `migrate()` once per container; each test in a transaction that's rolled back, or truncate its tables. **No H2**: it behaves differently from Postgres. |
| E2E | The installed app pointed at a fresh Postgres container with all migrations applied from scratch. |
| Lint | `squawk` on new migration files (flags locking/unsafe DDL). |

---

## PostgreSQL rules (all stacks)

- **Never edit a migration that has been applied** anywhere (another dev, CI, prod). Change the schema with a new migration.
- **Migrations are `Risk: high`**, as is any destructive DDL/DML (`DROP`, `TRUNCATE`, mass `DELETE`/`UPDATE`), transaction isolation changes, and raw SQL built from input.
- **Integration tests use a real Postgres**, never an in-memory substitute or a mocked driver; their SQL behavior differs.
- **Schema conventions:** `snake_case`; `bigint GENERATED ALWAYS AS IDENTITY` or `uuid` primary keys; `timestamptz` (never `timestamp`); foreign keys with an index on the FK column; `NOT NULL` by default; constraints (`UNIQUE`, `CHECK`, FKs) in the database, not only in app code.
- **Least privilege:** the app connects as a role that owns no superuser rights; migrations may use a separate role.
- **Agents never touch a non-local database.** `psql`, `dropdb`, and volume-deleting commands need permission (see `hooks.json`).
- **Simplicity (Ponytail):** use Postgres features (constraints, `ON CONFLICT`, generated columns, `JSONB`, window functions) before writing app code that does the same thing. Never remove a constraint for simplicity.
