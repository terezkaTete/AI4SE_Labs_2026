# dragon-rider-store-willow-ledger

Maven module folder for the `dragon-rider-store-willow-ledger` jar. This folder holds the module's `pom.xml`. The Java code and tests live under `src/`, which is where the `org.dragonrider.willowledger` store code is.

## Files

- `pom.xml`: Maven build for the module. Packaging `jar`, artifactId `dragon-rider-store-willow-ledger`, parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Property `license.licenseResolver` = `${project.baseUri}/../src/license`.
  - Compile dependencies: `dragon-rider-core` (`${project.version}`), `spring-jdbc`, `spring-context`. Versions for the Spring artifacts are not set here.
  - Test-scope dependencies: `dragon-rider-test` (`${project.version}`), `junit`, `spring-test`, `hsqldb`, `logback-classic`, `jcl-over-slf4j`.

## Subfolders

- `src/`: Source root with `main/` (production code) and `test/` (tests and test resources). Read `src/AGENTS.md` first, then the AGENTS.md of the subfolder that matches your task.

## Configuration and instantiation

- The only configuration in this folder is the `pom.xml` properties and dependency list.
- The store beans need a `DataSource`. Wiring is described in `src/main/java/org/AGENTS.md`.
- Test configuration is the Spring XML context `src/test/resources/applicationContext-jdbc-test.xml`.

## Gotchas

- `hsqldb` is test-scoped only. Production code must not depend on it.
- Production classes go under `src/main/java/` and test classes under `src/test/java/`. Keep them separate.
- Test configuration and SQL fixtures go under `src/test/resources/`.
- The test context loads `schema-ddl.sql` and `ff-store.sql` from the classpath. `schema-ddl.sql` is not in `src/test/resources/`, so the schema must come from another classpath location.
- Store tests use JUnit 4. Their setup and known inconsistencies are in `src/test/java/org/dragonrider/test/store/AGENTS.md`.
- Known production pitfalls are listed in `src/main/java/AGENTS.md`. They include the unused timestamp argument of `AuditLedger.getEventByUUID` and the `CustodyLedger.updateProperty` statements running without `@Transactional`.
