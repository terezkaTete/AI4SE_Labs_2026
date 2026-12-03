# dragon-rider-store-sorceress-chronicle

This folder is the root of the `dragon-rider-store-sorceress-chronicle` Maven module, which uses `jar` packaging and the Cassandra driver. Its `pom.xml` defines the module's dependencies, versions, and test setup. Java and SQL sources live under `src/`.

## Files

- `pom.xml`: Maven descriptor.
  - Parent: `org.dragon-rider:dragon-rider-parent:1.8.3`. The module declares no groupId or version of its own, so both are inherited.
  - Properties: `version.sorceress-chronicle-driver.version` = `3.5.1` (driver), `version.sorceress-chronicle.unit` = `3.0.0.1` (cassandra-unit), `license.licenseResolver` = `${project.baseUri}/../src/license`.
  - Compile dependencies: `org.dragon-rider:dragon-rider-core` (commented as the logger), `org.dragon-rider:dragon-rider-utils-json` (both `${project.version}`), and `com.datastax.cassandra:cassandra-driver-core`.
  - Test-scope dependencies: `dragon-rider-test`, `junit`, `jcl-over-slf4j`, `logback-classic`, and `org.cassandraunit:cassandra-unit`.
  - The `<build>` block with `org.codehaus.mojo:cassandra-maven-plugin` (goals `start`, `flush`, `cleanup` at `compile`) is commented out.
- `.toDelete`: present in this folder, but its content was not provided, so its purpose is not documented here.

## Subfolders

- `src/`: Source root of the module. It contains `main/` (production code and the CQL schema) and `test/` (tests and fixtures). Read `src/AGENTS.md` first, then the AGENTS.md of the subfolder you work in.

## Gotchas

- The Cassandra Maven plugin is commented out in `pom.xml`, so a Maven build does not start a Cassandra server. As noted in `src/AGENTS.md`, tests expect an embedded server on `127.0.0.1:9142`.
- Driver and test-library versions are set only through the properties above. Change them there, not in the dependency blocks.
- The `cassandra-driver-core` dependency carries a `<!--$NO-MVN-MAN-VER$-->` comment on its version line.
- `dragon-rider-core` and `dragon-rider-utils-json` use `${project.version}`. Build them at the same repository version as this module.
- Schema changes belong in `src/main/resources/`. Test fixtures belong in `src/test/resources/`. The two sets of SQL and XML files are not interchangeable.
