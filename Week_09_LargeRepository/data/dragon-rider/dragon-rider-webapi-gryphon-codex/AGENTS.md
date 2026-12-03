# dragon-rider-webapi-gryphon-codex

Maven module (`jar` packaging) of the DragonRider project that builds the Gryphon Codex web API on Jersey 2. This folder holds the module's `pom.xml` and the `src/` source tree. The Java sources are under `src/`.

## Files

- `pom.xml`: Module build descriptor. Parent is `org.dragon-rider:dragon-rider-parent:1.8.3`. Property `version.jackson` is `2.10.0`. Property `license.licenseResolver` points to `${project.baseUri}/../src/license`.
  - Main dependencies: `dragon-rider-webapi` (with `jsr311-api` excluded), `dragon-rider-utils-json`, `javax.ws.rs-api` 2.0.1, Jackson 2.10.0 modules (core, databind, annotations, dataformat-xml, dataformat-yaml, datatype-joda, jaxrs-base, jaxrs-json-provider), Jersey 2.x (client, common, server, media-json-jackson, container-servlet, grizzly-connector), `grizzly-http-servlet` 2.3.23, `swagger-jersey2-jaxrs`, `jsr250-api` 1.0.
  - `javax.servlet-api` 3.0.1 is `provided` scope.
  - Test scope: `dragon-rider-test`, `spring-test`, `junit`, `mockito-all`, `jcl-over-slf4j`, `logback-classic`.
  - Surefire: `skip` false, `testFailureIgnore` false, `argLine` `-Xms128M -Xmx512M -enableassertions`, `forkMode` `always`.

## Subfolders

- `src/`: Source root with no files of its own. Contains `main/` (production code, package `org.dragonrider.web`) and `test/` (tests and XML contexts under `test/resources/`). Read `src/AGENTS.md` for layout rules and `main/AGENTS.md` or `test/AGENTS.md` for details.

## Gotchas

- `dragon-rider-webapi` and `dragon-rider-utils-json` use `${project.version}`. Build the whole multi-module project from the repository root so these sibling artifacts resolve to the same version.
- `jsr311-api` is excluded from `dragon-rider-webapi`. The JAX-RS API comes from `javax.ws.rs-api` 2.0.1 instead.
- `javax.servlet-api` is `provided`. Servlet classes are available at compile time and in tests but are not packaged in the jar, so the servlet container must supply them at runtime.
- Jackson versions are controlled by the single `version.jackson` property. Change it there, not in each dependency.
- Test-only dependencies (`dragon-rider-test`, `spring-test`, Grizzly test-framework providers are not test-scoped but are used for integration tests) must not be promoted to compile scope.
- Surefire runs with a fixed heap (`-Xmx512M`) and `forkMode` set to `always`. Memory-heavy tests may need the `argLine` value raised.
