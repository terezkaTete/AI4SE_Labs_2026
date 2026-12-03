# dragon-rider-store-dragon-hoard

Maven jar module for the DragonHoard store, which holds the DragonHoard database and relic vault code. It builds on `dragon-rider-core` and `dragon-rider-utils-json`, and its Java code lives under `src/`.

## Important files

- `pom.xml`: Module build file. Artifact `org.dragon-rider:dragon-rider-store-dragon-hoard`, packaging `jar`, parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
- `pom.xml` compile dependencies: `dragon-rider-core` and `dragon-rider-utils-json` (both `${project.version}`), `org.lightcouch:lightcouch:0.2.0`, `org.ektorp:org.ektorp:1.5.0`, `org.ektorp:org.ektorp.spring:1.5.0`, `commons-codec:1.13`, and `org.projectlombok:lombok:1.18.10`.
- `pom.xml` test dependencies: `dragon-rider-test`, `spring-test`, `junit`, `mockito-all`, `jcl-over-slf4j`, `logback-classic`, and `testcontainers:1.11.2`. The test-scoped entries other than `dragon-rider-test` and `testcontainers` have no version in this pom.
- `pom.xml` property `license.licenseResolver` points to `${project.baseUri}/../src/license`.

No Java classes are in this folder. Source code is under `src/`.

## Subfolders

- `src/`: Source root. Production code is in `src/main/`, and tests and fixtures are in `src/test/`. See `src/AGENTS.md`.

## Gotchas

- Run Maven from this folder. The parent POM supplies the build configuration, and the `dragon-rider-core`, `dragon-rider-utils-json`, and `dragon-rider-test` artifacts must resolve at `${project.version}`.
- Lombok is a regular (compile-scope) dependency, so annotation processing is needed for code in `src/main/`.
- The DragonHoard store tests under `src/test/java/org/dragonrider/dragonhoard/store/` are disabled. `PropertyStoreDragonHoardTest` has a class-level `@Ignore`, and the setup in the other two store test classes is inside block comments.
- Re-enabling those tests needs Testcontainers imports and a `dragonhoard:latest` container on port `5984`, with `DRAGONHOARD_USER` and `DRAGONHOARD_PASSWORD` set to `dragonrider`.
- Because of the disabled tests, a passing `src/test/java` run gives no signal about the DragonHoard stores.
