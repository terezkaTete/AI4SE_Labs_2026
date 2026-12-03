# kv

Key/value store abstraction for DRAGONRIDER core. It maps features, properties, and audit events onto a generic `KeyValueDriver<K, V>`, with mapper-based serialization. Concrete drivers and mappers live outside this folder.

## Files

- `KeyValueDriver.java`: Interface for the K/V backend. Core methods are `existKey`, `putValue`, `getValue`, and `deleteKey`. It also provides key builders (`getFeatureKey`, `getPropertyKey`, `getHitCountKey(Event)`, `getMissKey(Event)`, `getAuditTrailKey(Event)`) and name registries (`registerFeature`/`registerProperty`, `getFeatureList`/`getPropertyList`).
- `KeyValueRelicVault.java`: Abstract `AbstractRelicVault` for `Feature` CRUD (`create`, `read`, `readAll`, `update`, `delete`, `exist`, `clear`). Constructors take `(driver)` or `(driver, FeatureMapper<VALUE>)`. Throws `FeatureAlreadyExistException` and `FeatureNotFoundException`.
- `KeyValuePropertyStore.java`: Extends `AbstractPropertyStore` for `Property` CRUD (`createProperty`, `readProperty`, `deleteProperty`, `readAllProperties`, `listPropertyNames`, `existProperty`, `clear`). Constructors take `(driver)` or `(driver, PropertyMapper<VALUE>)`. Throws `PropertyAlreadyExistException` and `PropertyNotFoundException`.
- `KeyValueEventRepository.java`: Extends `AbstractEventRepository`. `saveEvent` routes by action: `ACTION_CHECK_OK` goes to the hit-count key, `ACTION_CHECK_OFF` to the miss key, and anything else to the audit-trail key. Values are serialized with `eventMapper.toStore(e)`. Most query methods (`getEventByUUID`, `getUserHitCount`, `getAuditTrail`, and others) return `null`, and the purge methods are no-ops.

## Configuration and wiring

- No annotations and no config keys. Instances are created by constructor or by subclasses/callers, passing a `KeyValueDriver` and a mapper.
- Each class exposes `getDriver()`/`setDriver()`. The getter throws `IllegalStateException` if the driver is null.
- `getFeatureMapper()`, `getPropertyMapper()` also throw `IllegalStateException` when unset.
- Depends on `org.dragonrider.audit.*`, `org.dragonrider.mapper.*` (`FeatureMapper`, `PropertyMapper`, `EventMapper`), `org.dragonrider.property.store.AbstractPropertyStore`, `org.dragonrider.store.AbstractRelicVault`, `org.dragonrider.utils.Util`, and `org.dragonrider.core.Feature`.

## Gotchas

- `KeyValueEventRepository.eventMapper` is `protected` with no constructor argument and no setter. It is never assigned in this folder, so `saveEvent` throws `NullPointerException` unless a subclass sets it.
- `KeyValuePropertyStore.createProperty` and `readAllProperties` use the `propertyMapper` field or `getPropertyMapper()` directly. Without a mapper, creation fails with an NPE, while reads fail with the `IllegalStateException` above.
- `clear()` in the vault and property store iterates `getFeatureList()`/`getPropertyList()` and calls `delete`/`deleteProperty`, which unregisters each name from the registry. Only safe if the driver returns a copy, not a live view. (Inference from the code; the driver implementation is not in this folder.)
- Key formats and registry behavior are defined by the driver implementation, not here. Check the concrete `KeyValueDriver` before assuming a key layout.
- Some Javadoc is copy-pasted (for example, `KeyValueDriver` says "Minimal implementation of key/Store", and `KeyValueEventRepository` documents a `@param <D>` that does not exist). Trust the code over the comments.
