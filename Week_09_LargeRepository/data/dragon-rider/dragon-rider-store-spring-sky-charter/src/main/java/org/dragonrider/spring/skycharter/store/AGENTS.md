# store

Adapters that connect DRAGONRIDER's property store to Spring Cloud Config. `DragonRiderPropertyStoreSpringConfig` exposes a Spring `PropertySource` as a read-only DRAGONRIDER `AbstractPropertyStore`. `DragonRiderEnvironmentRepository` is an unimplemented Spring Cloud Config `EnvironmentRepository` stub. Module: `dragonrider-store-spring-skycharter`.

## Files

- **DragonRiderPropertyStoreSpringConfig.java**: Read-only `AbstractPropertyStore` backed by a Spring `PropertySource<Property<?>>`.
  - Constructor: `DragonRiderPropertyStoreSpringConfig(PropertySource<Property<?>> myPropertySource)` stores the source. No Spring annotations; it is created by hand.
  - `existProperty(String name)`: calls `Util.assertHasLength(name)`, then `propertySource.containsProperty(name)`.
  - `readProperty(String name)`: returns `propertySource.getProperty(name)` cast to `Property<?>`. No null check.
  - `readAllProperties()`: builds a `HashMap` from `listPropertyNames()` and `readProperty()`.
  - `listPropertyNames()`: returns `Util.set(...getPropertyNames())` only if the check passes, otherwise an empty `HashSet`.
  - `clear()`, `createProperty(Property<T>)`, `deleteProperty(String)`: always throw `UnsupportedOperationException` ("Spring property source are readOnly").
  - Depends on `org.dragonrider.property.store.AbstractPropertyStore`, `org.dragonrider.property.Property`, `org.dragonrider.utils.Util`, and `org.springframework.core.env.{EnumerablePropertySource, PropertySource}`.

- **DragonRiderEnvironmentRepository.java**: Implements Spring Cloud Config's `EnvironmentRepository`.
  - `findOne(String application, String profile, String label)` is a stub that returns `null`, marked TODO.
  - Depends on `org.springframework.cloud.config.environment.Environment` and `org.springframework.cloud.config.server.environment.EnvironmentRepository`.
  - No annotations or configuration keys are declared here. Any Spring Cloud Config server wiring must come from outside this folder.

## Gotchas

- `DragonRiderEnvironmentRepository.findOne` returns `null`. Any Config Server request routed to it will get no environment. Treat it as unfinished.
- `DragonRiderPropertyStoreSpringConfig` is read-only. Writes must fail with `UnsupportedOperationException`. Do not call `createProperty`, `deleteProperty`, or `clear` expecting persistence.
- `listPropertyNames()` tests `propertySource.getClass().isAssignableFrom(EnumerablePropertySource.class)`. This is the reverse of the intended `instanceof` check. For a concrete enumerable source it is false, so the method returns an empty set. `readAllProperties()` then returns an empty map. Enumeration of properties is therefore unreliable.
- `readProperty` casts the raw `getProperty` result to `Property<?>` without checking the type. A source holding non-`Property` values raises `ClassCastException`. It returns `null` for missing names; callers should check `existProperty` first.
- `existProperty` rejects empty or null names through `Util.assertHasLength`. The exact exception type is defined in `org.dragonrider.utils.Util`, which is outside this folder.
- No thread-safety guarantees are stated in these files. The constructor-supplied `PropertySource` is assumed to be safe to read.
