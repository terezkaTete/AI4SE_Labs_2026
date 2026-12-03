# api

REST API implementation (Jersey / JAX-RS) for DragonRider, served under `/dragonrider/...`. This folder holds the Jackson provider, the Swagger configuration, and the package entry point; the endpoints live in `resources/`.

## Important files

- `DragonRiderJacksonMapper.java`: `@Provider` class extending `DragonRiderCustomObjectMapper` and implementing `ContextResolver<ObjectMapper>`. `getContext(Class<?>)` returns the inherited `defaultObjectMapper`.
- `DragonRiderSwaggerConfiguration.java`: `public final` class with a private constructor. A static initializer builds a Swagger `BeanConfig` (title, description, license, `setResourcePackage("org.dragonrider.web.api.resources")`, `setScan(true)`) and registers it via `ScannerFactory.setScanner`. `static getBeanConfig()` returns it.
- `package-info.java`: package Javadoc ("Implementation of REST API using Jersey.") only.

## Collaborators

- `org.dragonrider.utils.json.DragonRiderCustomObjectMapper` (superclass of the mapper, supplies `defaultObjectMapper`).
- Swagger `io.swagger.config.ScannerFactory` and `io.swagger.jaxrs.config.BeanConfig`.
- JAX-RS `javax.ws.rs.ext.ContextResolver` and `@Provider`.
- Resource classes in `resources/` (scanned by Swagger through the resource package).

## Subfolders

- `resources/`: JAX-RS resource classes for `/dragonrider/...` endpoints and the exception-to-HTTP mapping. Look here when adding or changing an endpoint or status code. See `resources/AGENTS.md`.
- `resources/domain/`: request and response beans (Jackson/Swagger DTOs) used by those resources. Look here when a JSON shape changes. See `resources/domain/AGENTS.md`.
- `security/`: thread-local holder for the JAX-RS `SecurityContext` and the default `SecurityContext` implementation. Look here when authentication or role checks are involved. See `security/AGENTS.md`.

## Gotchas

- `DragonRiderJacksonMapper` is a JAX-RS `@Provider`, so the runtime discovers and instantiates it. Do not create it manually.
- Swagger scanning is set up in the static initializer of `DragonRiderSwaggerConfiguration`. The class must be loaded (via `getBeanConfig()` or another reference) before scanning runs.
- `DragonRiderSwaggerConfiguration.getBeanConfig()` has an unfinished Javadoc (`Allows to TODO`).
- The `package-info.java` and license headers reference different module names (`dragonrider-webapi`, `dragonrider-core`) and years; these are not functional.
