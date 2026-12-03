# dragon-rider-webapi

Maven jar module of dragon-rider that provides the Web API (REST resources with JAX-RS and Swagger integration) on top of `dragon-rider-core`. This folder holds only the build descriptor. All code lives under `src/`.

## Important files

- `pom.xml`: Build descriptor. Artifact `org.dragon-rider:dragon-rider-webapi` (packaging `jar`, version `${project.version}`), parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
- `pom.xml` dependencies:
  - `dragon-rider-core` and `dragon-rider-utils-json`: core domain and JSON utilities, both at `${project.version}`.
  - `jsr311-api` (`javax.ws.rs`): JAX-RS API, marked `<optional>true</optional>`. The pom comment says it is not included in GryphonCodex.
  - `swagger-annotations` and `swagger-jaxrs` (`io.swagger`): API documentation annotations and JAX-RS Swagger integration.
  - `jackson-annotations` (`com.fasterxml.jackson.core`): JSON mapping annotations.
  - `jsr250-api` 1.0 (`javax.annotation`): common annotations.
  - `junit`: test scope only.
- `pom.xml` property `license.licenseResolver` = `${project.baseUri}/../src/license`: license resolver path, one level above this module.

## Subfolders

- `src/`: Source root. Holds the `main/` tree, which contains the production Java code in the `org.dragonrider` package, including the REST layer. Look here for any code change. See `src/AGENTS.md`.

## Gotchas

- This folder contains no Java sources. Do not add `.java` files here; they belong under `src/main/java/org/dragonrider/`.
- `jsr311-api` is optional, and Maven does not propagate optional dependencies. Consumers that run the JAX-RS resources must supply `javax.ws.rs` themselves.
- `dragon-rider-core` and `dragon-rider-utils-json` are pinned to `${project.version}`, so this module must be built against matching versions of those modules.
- Keep the package `org.dragonrider.web` intact. Runtime and Swagger scanning rely on `org.dragonrider.web.api.resources` (see `src/AGENTS.md`).
