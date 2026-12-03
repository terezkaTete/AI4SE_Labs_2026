# client

Package `org.dragonrider.citadelwatch.client` holds the client-side entry points for declaring stores that connect to the remote CITADELWATCH application. Currently the three classes are empty placeholders with no methods, fields, or annotations.

## Files

- `package-info.java`: Package Javadoc stating "Declare your stores to remote CITADELWATCH application." Author tag: Cedrick Lunven (@clunven). License header says `dragonrider-core`, while the other files say `dragonrider-citadelwatch`.
- `EventRepositoryCitadelWatchClient.java`: Public empty class `EventRepositoryCitadelWatchClient`. Intended as the client for an event repository; no methods yet.
- `PropertyStoreCitadelWatchClient.java`: Public empty class `PropertyStoreCitadelWatchClient`. Intended as the client for a property store; no methods yet.
- `RelicVaultCitadelWatchClient.java`: Public empty class `RelicVaultCitadelWatchClient`. Intended as the client for a relic vault; no methods yet.

## Subfolders

None.

## Gotchas

- The classes have no public methods, constructors beyond the implicit default, config keys, or annotations, so they cannot be instantiated for useful work yet. Check the source before assuming any remote-call behavior.
- No connection settings, endpoints, or init-params are defined in this folder. Look elsewhere in the `dragonrider-citadelwatch` module for configuration.
- The class names suggest a pairing with the stores of the same names in other modules, but this folder does not reference them. Verify any dependency in the code before relying on it.
- The license header in `package-info.java` names a different module (`dragonrider-core`) than the other files. Do not treat it as evidence of module ownership.
