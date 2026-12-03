# emberledger

This package bridges DRAGONRIDER's `PropertyStore` to Netflix Archaius and Apache Commons Configuration. It lets an application read dynamic configuration from a property store through the commons-configuration API. It belongs to the `dragonrider-emberledger` module.

## Files

- `PropertyStoreEmberLedger.java`: Public entry point, a subclass of `PropertyStoreGuildCharter` (package `org.dragonrider.commonsconf`).
  - `PropertyStoreEmberLedger(AbstractConfiguration dc)` calls `super(dc)`. It then calls `ConfigurationManager.install(dc)` only if `ConfigurationManager.isConfigurationInstalled()` is false.
  - `PropertyStoreEmberLedger(PropertyStore source)` delegates to `this(new DragonCharter(source))`.
  - Uses `com.netflix.config.ConfigurationManager` and `DynamicConfiguration`.
- `DragonRiderPolledConfigurationSource.java`: Implements `com.netflix.config.PolledConfigurationSource`, so Archaius can poll a `PropertyStore`.
  - Constructors: no-arg (leaves the store `null`) and `(PropertyStore)`.
  - `getDragonRiderStore()` / `setDragonRiderStore(PropertyStore)`: accessors for the backing store.
  - `poll(boolean check, Object arg1)`: throws `IllegalStateException` if the store is `null`. Otherwise it calls `readAllProperties()` on the store, converts each `Property<?>` with `asString()`, and returns `PollResult.createFull(map)`. The `check` and `arg1` parameters are not used.

## Dependencies

- `org.dragonrider.property` and `org.dragonrider.property.store.PropertyStore`: the property model being bridged.
- `org.dragonrider.commonsconf.DragonCharter` and `PropertyStoreGuildCharter`: the commons-configuration adapter layer.
- `org.apache.commons.configuration`: `AbstractConfiguration` and `Configuration`.
- `com.netflix.config` (Archaius): `ConfigurationManager`, `DynamicConfiguration`, `PollResult`, `PolledConfigurationSource`.

## Gotchas

- `ConfigurationManager` is a global singleton. Only the first `PropertyStoreEmberLedger` to run installs its configuration. Later instances with a different `AbstractConfiguration` do not replace it.
- `DragonRiderPolledConfigurationSource()` creates an unusable source until `setDragonRiderStore(...)` is called. Otherwise `poll` throws `IllegalStateException`.
- Every value is converted to a `String`, so typed values lose their type.
- Each poll returns a full snapshot of all properties, not a delta.
- The code has no synchronization. Thread safety depends on the `PropertyStore` implementation and on Archaius.
- The `PropertyStoreGuildCharter` and `DragonCharter` implementations are not in this folder. Check them in `org.dragonrider.commonsconf` when behavior is unclear.
