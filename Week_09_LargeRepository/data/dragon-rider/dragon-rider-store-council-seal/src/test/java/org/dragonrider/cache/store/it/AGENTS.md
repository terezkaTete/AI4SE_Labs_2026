# it

Integration tests (JUnit 4, `@Ignore`d by default) that run the shared store test suites against a live CouncilSeal instance. Each class binds a CouncilSeal-backed store to the common test support classes from `dragonrider-test`.

## Files

- `PropertyStoreCouncilSealTestIT.java`: extends `PropertyStoreTestSupport`. Overrides `initPropertyStore()` to create a `CouncilSealConnection` and wrap it in a `PropertyStoreCouncilSeal`, then calls `importPropertiesFromXmlFile("dragonrider.xml")`. Class is annotated `@Ignore`.
- `RelicVaultCouncilSealTestIT.java`: extends `RelicVaultTestSupport`. Overrides `initStore()` to create a `CouncilSealConnection` and wrap it in a `RelicVaultCouncilSeal`, then calls `importFeaturesFromXmlFile("dragonrider.xml")`. Returns a `RelicVault`. Class is annotated `@Ignore`.

## Collaborators

- `org.dragonrider.councilseal.CouncilSealConnection`: no-arg constructor used by both tests; the connection is the only link to the CouncilSeal server.
- `org.dragonrider.councilseal.store.PropertyStoreCouncilSeal` and `RelicVaultCouncilSeal` (module `dragonrider-store-councilseal`): the stores under test.
- `org.dragonrider.property.store.PropertyStore`, `org.dragonrider.core.RelicVault`: interfaces returned by the init methods.
- `org.dragonrider.test.propertystore.PropertyStoreTestSupport`, `org.dragonrider.test.store.RelicVaultTestSupport`: base classes that supply the test methods.

## Gotchas

- Both classes are `@Ignore`d, so they do not run in a normal build. Remove or override the annotation to run them manually against a live CouncilSeal instance.
- Tests need a running CouncilSeal server reachable through `CouncilSealConnection`. The connection is created with no arguments here, so its target comes from its own defaults or configuration, which are not shown in this folder.
- The `dragonrider.xml` file is loaded by name, and the code shows no path resolution. Confirm it is on the test classpath before running.
- The two classes use different import methods (`importPropertiesFromXmlFile` vs. `importFeaturesFromXmlFile`). Do not assume they are interchangeable when adding new tests.
- Each `init*` method creates a new store on every call. The base test classes decide how often that happens; this folder does not manage lifecycle or cleanup.
