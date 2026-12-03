# lab

Core abstractions for evaluating conditional properties (feature flipping) in dragonrider-core. A `ConditionalProperty` delegates its value resolution to a pluggable `PropertyEvaluationStrategy`, parameterized by a `PropertyExecutionContext`. This folder also holds a `PropertyFeature` property type and an incomplete `RelicVaultOverPropertyStore` adapter.

## Files

- `ConditionalProperty.java`: abstract `Property<T>` subclass. Field `protected PropertyEvaluationStrategy<T> strategy`. `getValue()` delegates to `strategy.getValue(this, null)` when a strategy is set, otherwise returns `super.getValue()`. `getValue(PropertyExecutionContext)` passes the context to the strategy; a null context falls back to `getValue()`.
- `PropertyEvaluationStrategy.java`: interface `<T>`. `void init(String propertyName, Map<String,String> initParam)`, `Map<String,String> getInitParams()`, `T getValue(Property<?> prop, PropertyExecutionContext ctx)`. Implementations live outside this folder.
- `PropertyExecutionContext.java`: name-keyed bag of parameters (`Map<String,Object>`, transient). Constructors: no-arg, and `(Map<String,Object> init)`, which stores the map by reference. Methods: `addValue(key, value)`, `containsKey(key)`, `getValue(key, required)`, and typed getters `getString`, `getBoolean`, `getInt`, `getDouble`, `getDate`, each with an optional `required` flag. Each overload has a no-`required` form that defaults to `false`.
- `PropertyFeature.java`: `Property<Feature>` wrapper for `org.dragonrider.core.Feature`. Constructors take a name, `(uid, String value)`, a `Feature`, or `(uid, Feature)`. `fromString(String)` builds `new Feature(v)`; its TODO notes that JSON parsing is pending.
- `RelicVaultOverPropertyStore.java`: `AbstractRelicVault` implementation backed by `org.dragonrider.property.store.PropertyStore`. Set via constructor or `setPropertyStore`. `getPropertyStore()` throws `IllegalStateException` if none was set. `enable`/`disable` read the `PropertyFeature`, toggle the feature, and write back its JSON. `create` is implemented. `exist` is implemented.

## Gotchas

- `RelicVaultOverPropertyStore` has no-op or stub bodies for `read` (returns null), `readAll`, `delete`, `update`, role and group methods, `clear`, and `readAllGroups`. Do not assume they work.
- `enable`, `disable`, and `create` call `assertFeatureExist`/`assertFeatureNotExist`/`assertFeatureNotNull`, inherited from `AbstractRelicVault`. Those helpers are not in this folder.
- `enable`/`disable` cast the stored property to `PropertyFeature` and fail with `ClassCastException` if the stored type differs.
- `PropertyExecutionContext.getInt`, `getBoolean`, `getDouble`, `getDate`, and `getString` throw `IllegalArgumentException` on a type mismatch. A missing key returns null unless `required` is true, which throws. A `null` value in the map also yields null.
- `ConditionalProperty.strategy` is null by default. Without a strategy, `getValue` returns the plain stored value.
- `PropertyEvaluationStrategy.init` and `getInitParams` are the only setup hooks. Nothing in this folder calls them.

## Subfolders

None.
