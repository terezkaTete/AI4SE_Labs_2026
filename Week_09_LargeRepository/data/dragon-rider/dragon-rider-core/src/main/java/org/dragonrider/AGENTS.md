# dragonrider

Root package of `dragonrider-core`. `DragonRider` is the public API for working with feature toggles and properties. It wires together the `RelicVault` (feature store), `PropertyStore`, `AuthorizationsManager`, and audit `EventRepository`, and `package-info.java` holds only the package Javadoc.

## Important files

- `DragonRider.java`: Principal class and public entry point.
  - Constructors: `()` (in-memory stores, for IoC), `(String xmlFile)`, `(InputStream)`. The `(String)` constructor builds `InMemoryRelicVault` and `InMemoryPropertyStore` from the XML file, and `(InputStream)` builds only the vault.
  - Feature checks: `check(String featureID)` uses the thread-local `ToggleContext`. The overload `check(featureID, ToggleContext)` takes an explicit context.
  - Fields: `fstore` (`RelicVault`), `pStore` (`PropertyStore`), `authorizationsManager`, `eventRepository`, `eventPublisher`, `enableAudit`, `autocreate`, and `alterBeanThrowInvocationTargetException` (default `true`).
  - Uses `EventBuilder`, `EventPublisher`, `RelicVaultAuditProxy`, `PropertyStoreAuditProxy`, `DragonRiderCacheProxy`, `XmlConfig`, `XmlParser`, `ToggleContext`, `ToggleDoctrine`, and `FeatureNotFoundException`.
- `package-info.java`: Package Javadoc only.

## Subfolders

None.

## Gotchas

- Instantiation is done by `new` or by IoC. The no-arg constructor leaves the stores in memory, so setters must be used to configure a persistent backend.
- `autocreate` is `false` by default. Checking an unknown feature then throws `FeatureNotFoundException`.
- `check(String)` reads a `ThreadLocal<ToggleContext>`, so the context must be set on the calling thread. Otherwise `get()` returns `null`.
- `version` comes from `getPackage().getImplementationVersion()` and is `null` when the JAR manifest lacks that entry.
- `shutdownEventPublisher` is `volatile`. `initialized` and the store fields are not, so configure the instance before sharing it between threads.
- `enableAudit` is `false` by default. No events are published until it is turned on, and `EventPublisher` failures are silent.
- The class's sub-packages (`audit`, `cache`, `conf`, `core`, `store`, `strategy`, `web`, and others) hold the implementations. Read their AGENTS.md files before changing behavior.
