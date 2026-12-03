# core

Core domain classes of the DragonRider feature-toggle library (`org.dragonrider.core`). It defines the `Feature` bean, the `ToggleDoctrine` strategy interface, the `ToggleContext` evaluation parameter holder, and the `RelicVault` persistence repository interface.

## Important files

- `Feature.java` - Serializable feature flag identified by `uid`. Key fields: `enable`, `description`, `group`, `permissions` (TreeSet of roles), `toggledoctrine`, `customProperties` (Map of `Property<?>`). Constructors range from `Feature(String uid)` to `Feature(String uid, boolean penable, String pdescription, String group, Collection<String> auths, ToggleDoctrine strat)`, plus copy constructor `Feature(Feature f)`. Throws `IllegalArgumentException` if `uid` is null or empty. Uses `PropertyNotFoundException`, `PropertyFactory`, `JsonUtils`, `MappingUtil`, `Util`.
- `RelicVault.java` - Persistence interface (repository) for `Feature`. Methods: `create`, `read`, `readAll`, `update`, `delete`, `exist`, `enable`, `disable`, `grantRoleOnFeature`, `removeRoleFromFeature`, `addToGroup`, `removeFromGroup`, `readGroup`, `readAllGroups`, `enableGroup`, `disableGroup`, `existGroup`, `importFeatures`, `clear`, `createSchema`. Implementations are provided by backend modules (JDBC, ShamanScroll, SorceressChronicle, RavenRoost, PhoenixNest, InMemory). `createSchema()` creates tables/collections/column families only if missing; some implementations do nothing.
- `ToggleDoctrine.java` - Interface (extends `Serializable`) implemented by each flipping strategy. Methods: `init(String featureName, Map<String, String> initParam)`, `getInitParams()`, `evaluate(String featureName, RelicVault store, ToggleContext executionContext)` returning `boolean`. Enabling/disabling is handled by the flipper, not the strategy.
- `ToggleContext.java` - POJO holding the parameter map used during `ToggleDoctrine.evaluate`. Methods: `addValue(String, Object)`, `containsKey(String)`, `getValue(String, boolean required)`, and typed getters `getString`, `getBoolean`, `getInt`, `getDouble`, `getDate`, each with a `key` and optional `required` overload. Typed getters throw `IllegalArgumentException` on type mismatch; `getValue` throws when `required` is true and the key is missing. The `parameters` field is `transient`.
- `package-info.java` - Package Javadoc describing the core beans and interfaces.

## Gotchas

- `Feature` requires a non-empty `uid`; the other constructors fill in defaults (`enable=false`, empty `permissions`, `group` null when blank).
- `Feature(Feature f)` copies `permissions` and the toggle strategy from the source.
- `ToggleContext(Map)` stores the supplied map by reference; `ToggleContext(ToggleContext)` copies entries into a new map.
- `ToggleContext` typed getters require the stored value to already be of the exact type (for example, a `String` value is not converted to `Integer`).
- `permissions` are only meaningful when an `AuthorizationsManager` (in `org.dragonrider.security`) is provided; the core class itself does not enforce them.
- `RelicVault.createSchema()` may be a no-op depending on the backend, and it does not clear existing data.
- Javadoc in `RelicVault` is partly inaccurate (for example, `disable` describes creating and enabling a feature); rely on method signatures.

## Subfolders

None.
