# domain

Jackson and Swagger DTOs that expose DragonRider objects (features, groups, stores, caches, charts, monitoring, authorizations) as JSON for the web API. Most beans are built from a core, audit, or property object through a copy constructor.

## Key files

- `AuthorizationsManagerApiBean`: `@ApiModel("authorization")`. Copy constructor `(AuthorizationsManager)` sets `type` to the class name and `permissions` from `listAllPermissions()`.
- `BarChartApiBean`: `@ApiModel("barChart")`. Fields `title`, `series` (`List<Serie<Integer>>`). Constructor `(BarChart)` reads `getTitle()` and `getChartBars()`.
- `BarSeriesApiBean`: `@ApiModel("barSeries")`. Constructor `(Serie<Double>)`. Fields `label` (default "N/A"), `color` (default "FFFFFF"), `values` (Double, default 0D).
- `CacheApiBean`: `@JsonInclude(NON_NULL)`. Constructors `(RelicVault)` and `(PropertyStore)` fill `cacheProvider`, `cacheStore`, and feature or property names only when the source is a `DragonRiderCacheProxy`.
- `DragonRiderStatusApiBean`: `final`, `@JsonInclude(NON_NULL)`. Constructor `(DragonRider)` computes `uptime`, `autocreate`, `version`, and nests `RelicVaultApiBean`, `EventRepositoryApiBean`, and `AuthorizationsManagerApiBean` when non-null.
- `EventRepositoryApiBean`: Constructor `(EventRepository, Long start, Long end)` builds `EventQueryDefinition` (from/to set when non-null), then `eventsPie`, `barChart`, and `hitCount` (sum of pie sector values).
- `FeatureApiBean`: `@JsonInclude(NON_NULL)`. Copy constructor `(Feature)` maps `uid`, `enable`, `description`, `group`, `permissions`, `toggledoctrine`, and `customProperties` (a map keyed by property name).
- `FeatureMonitoringApiBean`: Only constructor is `(String uid)`. Holds `featureName`, `hitCount`, `eventsPie`, `barChart`.
- `GroupApiBean` / `GroupDescApiBean`: `groupName` plus features. `GroupApiBean` holds `List<FeatureApiBean>`. `GroupDescApiBean` holds `List<String>` and has `(String, List<String>)`.
- `PieChartApiBean` / `PieSectorApiBean`: Built from `PieChart` and `Serie<Integer>`. Sector `value` is a `double`.
- `PropertyApiBean`: Constructor `(Property<?>)` is null-safe. `asProperty()` reverses the mapping through `PropertyFactory.createProperty(name, type, value, description, fixedValues)`.
- `PropertyStoreApiBean`: Constructor `(PropertyStore)` sets `type`, `properties`, `numberOfProperties`, and `cache` (only for a `DragonRiderCacheProxy`).
- `RelicVaultApiBean`: Constructor `(RelicVault)` sets `type`, `features` (from `readAll().keySet()`), `groups` (from `readAllGroups()`), counts, and `cache` (only for a `DragonRiderCacheProxy`).
- `ToggleDoctrineApiBean`: Wraps `org.dragonrider.core.ToggleDoctrine`. Referenced by `FeatureApiBean`. The rest of the file was not reviewed.
- `package-info.java`: Package declaration file. Contents were not reviewed.

Beans use `@JsonProperty` on fields and Swagger `@ApiModelProperty` annotations. Dependencies come from `dragonrider-webapi`, including `org.dragonrider.core`, `org.dragonrider.audit`, `org.dragonrider.property`, `org.dragonrider.cache`, and `org.dragonrider.security`.

## Gotchas

- Copy constructors read from the domain object once. The beans are snapshots and do not update afterward.
- `BarChartApiBean(BarChart)` stores the `getChartBars()` list by reference, not a copy.
- `CacheApiBean` and `PropertyStoreApiBean` expose cache data only when the store is a `DragonRiderCacheProxy`. Other stores produce `cache` = null.
- `EventRepositoryApiBean` and `DragonRiderStatusApiBean` pass `null` start and end when building event data, so the query has no time bounds.
- `DragonRiderStatusApiBean` builds `uptime` with a stray `"` at the end of the last segment (`seconds\"`). This string is what the API returns.
- Several beans have no no-argument constructor (`BarChartApiBean`, `BarSeriesApiBean`, `CacheApiBean`, `FeatureMonitoringApiBean`, `PieChartApiBean`, `PieSectorApiBean`). Jackson cannot deserialize these from JSON without one.
- Only some beans use `@JsonInclude(NON_NULL)`. Others, including `BarChartApiBean` and `RelicVaultApiBean`, serialize nulls.
