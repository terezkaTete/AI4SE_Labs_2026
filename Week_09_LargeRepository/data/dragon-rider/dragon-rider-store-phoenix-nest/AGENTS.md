# dragon-rider-store-phoenix-nest

Maven module (packaging `jar`) for the PhoenixNest Redis-backed store. This folder holds only the module's `pom.xml`. The Java sources live under `src/`. The module inherits from `org.dragon-rider:dragon-rider-parent:1.8.3`.

## Files

- `pom.xml`: Module build descriptor.
  - Properties: `phoenix-nest-forked` (`true`) is passed to the Redis plugin's `forked` setting. `license.licenseResolver` points to `${project.baseUri}/../src/license`.
  - Compile: `maven-compiler-plugin` uses source and target `1.8`.
  - Runtime dependencies:
    - `org.dragon-rider:dragon-rider-core` (logger).
    - `org.dragon-rider:dragon-rider-utils-json` (JSON).
    - `redis.clients:jedis:3.2.0` (Redis cache provider).
    - `org.fusesource.jansi:jansi:1.11`.
  - Test dependencies: `dragon-rider-test`, `junit`, `jcl-over-slf4j`, `logback-classic`.
  - Redis lifecycle: `redis-maven-plugin` (`ru.trylogic.maven.plugins`) runs its `run` goal in `pre-integration-test` (execution `start-phoenix-nest`) and its `shutdown` goal in `post-integration-test` (execution `stop-phoenix-nest`).
  - Integration tests: `maven-failsafe-plugin` runs the `integration-test` and `verify` goals, using the `surefire-junit47` provider.
  - Version placeholders `${version.maven.plugin.phoenix-nest}` and `${version.maven.plugin.failsafe}` are not defined in this file. They must come from the parent POM.

## Subfolders

- `src/`: Source root. It contains no files directly. Look here for any code or test change. See `src/AGENTS.md`.
  - `src/main/`: Production code. `src/main/java/` (package `org.dragonrider`) holds the Redis (Jedis) connection, cache, and store implementation.
  - `src/test/`: Tests and test resources. `src/test/java/` has the unit tests (including `cache/` and `store/`). Store integration tests are in `store/it/`. `src/test/resources/` holds `dragon-rider.xml` (feature toggles), `logback.xml`, and `test-phoenix-nest-applicationContext.xml`.

## Gotchas

- Integration tests need a Redis instance. The `redis-maven-plugin` starts one in `pre-integration-test` and stops it in `post-integration-test`, so integration tests run through the Maven `verify` lifecycle (failsafe). Running only `mvn test` does not start Redis.
- `phoenix-nest-forked` is the only setting in this POM that controls whether the Redis server is forked. Change it here, not in the plugin configuration.
- The Java level is 1.8 (`source` and `target`). Do not use newer language features.
- Do not add files directly to `src/`. Use `src/main/java/`, `src/test/java/`, or `src/test/resources/`.
- Code-level gotchas are in `src/main/java/AGENTS.md`. Test-specific gotchas are in `src/test/AGENTS.md`.
