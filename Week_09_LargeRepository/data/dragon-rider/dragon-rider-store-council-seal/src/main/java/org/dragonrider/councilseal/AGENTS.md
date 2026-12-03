# councilseal

Java package wrapping the Consul-backed "councilseal" key/value store used by dragonrider. It provides the connection class that other modules use to read, write, and delete keys, plus the constants that define the key prefixes.

## Files

- `CouncilSealConnection.java`: `KeyValueDriver<String, String>` implementation that wraps a `com.orbitz.consul.Consul` instance.
  - `CouncilSealConnection()`: builds the default client with `Consul.builder().build()`.
  - `CouncilSealConnection(Consul definedCouncilSeal)`: throws `IllegalArgumentException` if the argument is null. Otherwise logs the peers from `statusClient().getPeers()` at INFO, which makes a call to Consul during construction.
  - `getCouncilSeal()`, `getAgentClient()`, `getHealthClient()`, `getKeyValueClient()`: return the Consul sub-clients. Each is created lazily on first call.
  - `existKey(String)`, `deleteKey(String)`, `putValue(String, String)`: delegate to the key/value client.
  - `getValue(String)`: throws `IllegalArgumentException` if the key is absent. It does not return null.
  - `getFeatureKey(String featureName)`: returns `DRAGONRIDER/FEATURES/` plus the name.
  - Private constants: `DRAGONRIDER/FEATURES_DICTIONARY` and `DRAGONRIDER/PROPERTIES_DICTIONARY` (comma-separated, `DICTIONARY_SEPARATOR = ","`). The class's own Javadoc lists the default Consul ports: 8300, 8301, 8302, 8400, 8500 (HTTP API), and 8600.
  - Uses `org.dragonrider.audit.Event`, `org.dragonrider.store.kv.KeyValueDriver`, and Guava `Optional`.
- `CouncilSealConstants.java`: public static key prefixes under `DRAGONRIDER/`:
  - `DRAGONRIDER_KEY_DRAGONRIDER` = `DRAGONRIDER`
  - `DRAGONRIDER_PREFIXKEY_FEATURES` = `DRAGONRIDER/FEATURES/`
  - `DRAGONRIDER_PREFIXKEY_PROPERTIES` = `DRAGONRIDER/PROPERTIES/`
  - `DRAGONRIDER_PREFIXKEY_AUDIT` = `DRAGONRIDER/AUDIT/`
  - `DRAGONRIDER_PREFIXKEY_HITS` = `DRAGONRIDER/HITS/`
  - `DRAGONRIDER_PREFIXKEY_MISS` = `DRAGONRIDER/MISS/`
- `package-info.java`: package Javadoc only ("Leverage on JSR107 to implement caches"). No code.

## Subfolders

- `store/`: `PropertyStoreCouncilSeal` and `RelicVaultCouncilSeal`, the storage adapters built on `CouncilSealConnection` with JSON mappers. Look there for property or feature persistence. See `store/AGENTS.md`.

## Gotchas

- The connection constructor contacts Consul immediately (`getPeers()`). Creating a `CouncilSealConnection` without a reachable Consul agent will fail or hang at that point.
- The no-arg constructor uses the default `Consul.builder().build()`. Pass an explicit `Consul` to target a specific cluster.
- `getValue` throws when a key is missing. Call `existKey` first if absence is expected.
- The error message in `getValue` says to edit `DRAGONRIDER/FEATURES_DICTIONARY` if a key was removed from Consul. Keys listed in the dictionaries must stay in sync with Consul.
- The `getAgentClient`, `getHealthClient`, and `getKeyValueClient` getters are lazy and have no synchronization. Concurrent first calls can create more than one client.
- `KDF` is a static `SimpleDateFormat`, which is not thread-safe.
- The Javadoc calls the Consul HTTP API "HERALDHALL" in places. The code uses `Consul`, so trust the class names.
