# resources

Test and sample configuration resources for the `dragon-rider-webapi-gryphon-codex` module. This folder holds Spring XML contexts and a feature-flag definition file used by tests and local runs.

## Files

- `dragon-rider.xml` - Feature-flag definition file. Root `<features>` contains `<feature uid description enable>` entries, optionally nested in `<feature-group name>`. A feature may have `<security><role name>` restricting access (e.g. `feat2` requires role `Users`) and a `<flipstrategy class>` with `<param name value>` children.
  - Strategies referenced: `org.dragon-rider.strategy.el.ExpressionFlipStrategy` (`expression`), `org.dragon-rider.strategy.ReleaseDateFlipStrategy` (`releaseDate`), `org.dragon-rider.strategy.PonderationStrategy` (`weight`), `org.dragon-rider.strategy.ClientFilterStrategy` (`grantedClients`), `org.dragon-rider.strategy.ServerFilterStrategy` (`grantedServers`).
  - Features `sayHello`, `feat3`, `feat4`, `feat5`, `feat6`, `feat7` are enabled; the others are disabled.
- `spring-context.xml` - Production-style Spring context. Defines bean `dragon-rider` (`org.dragon-rider.DragonRider`) with property `store` referencing `dragon-rider.store`. Bean `dragon-rider.store` is `org.dragon-rider.web.jersey2.store.RelicVaultHttp`, constructor arg index 0 `rootApiUrl` = `http://localhost:9998/dragon-rider`. Works with the Jersey 2 HTTP client store.
- `test-WebApi-context.xml` - Test Spring context using an in-memory store. Defines `dragon-rider` (`org.dragon-rider.DragonRider`, property `store`), `dragon-rider.store` (`org.dragon-rider.store.InMemoryRelicVault`, property `location` = `test-WebApi-dragon-rider.xml`), and `dragon-rider.webapi.store` (`org.dragon-rider.web.resources.RelicVaultResource`, property `store`), which exposes the store as a web resource.

## Gotchas

- Beans are wired only through the XML; there are no annotations here. Properties are set via setter injection (`<property>`), and `RelicVaultHttp` uses constructor injection (`rootApiUrl`).
- `spring-context.xml` points at `http://localhost:9998/dragon-rider`. The remote service must be running on that port or the HTTP store will fail at call time.
- `InMemoryRelicVault.location` refers to `test-WebApi-dragon-rider.xml`, which is not in this folder; verify it exists on the classpath before relying on it.
- `dragon-rider.xml` uses the `enable` attribute as a string flag and `releaseDate` in the format `yyyy-MM-dd-HH:mm`; a malformed date will break the strategy.
- Bean IDs and the `dragon-rider.store` reference must stay consistent across the contexts, since `RelicVaultResource` and `DragonRider` both depend on that name.
- Feature definitions are static test data; changing `enable` or strategy params changes test behavior without any code change.
- The XML license headers differ in copyright years and project name; leave them as-is.
