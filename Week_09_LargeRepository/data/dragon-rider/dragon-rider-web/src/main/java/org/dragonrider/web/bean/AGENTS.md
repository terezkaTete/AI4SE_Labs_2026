# bean

Web beans for the DragonRider web console: a view-model for the home page (`HomeBean`), a simple time interval holder (`Interval`), and shared string constants for views, content types, resources, and operations (`WebConstants`). Classes here are plain Java objects with no framework annotations.

## Files

- `HomeBean.java`: `Serializable` view-model for the home page. Implements `Serializable` with `serialVersionUID`.
  - Constructors: `HomeBean()` leaves all fields at their defaults; `HomeBean(DragonRider)` populates them from the instance.
  - `HomeBean(DragonRider)` reads `getVersion()`, `getStartTime()`, `getRelicVault()`/`getConcreteRelicVault()`, `getPropertiesStore()`/`getConcretePropertyStore()`, `getEventRepository()`, `getAuthorizationsManager()`, and `getCacheProxy()`.
  - Getters: `getVersion()`, `getUptime()`, `getSecurity()`, `getMonitoring()`, `getNbFeature()`, `getNbGroup()`, and others (the file is truncated after `getNbGroup`).
  - `setUptime(long startTime)` formats elapsed time as `"N days N hours N min N sec"` once, at call time. It is a snapshot, not a live value.
  - Store, security, monitoring, and caching names are the simple class name with suffixes stripped and lowercased (e.g. `...RelicVault` becomes a short name).
  - Collaborates with: `org.dragonrider.DragonRider`, `RelicVault`, `PropertyStore`, `EventRepository`, `AuthorizationsManager`, `DragonRiderCacheProxy`.
- `Interval.java`: plain bean with `long startTime` and `long endTime`. Constructors `Interval()` and `Interval(long start, long end)`; getters and setters for both. Not `Serializable`. The file does not state time units.
- `WebConstants.java`: `public` class of `static final` constants, no methods.
  - HTTP statuses: `STATUS_BADREQUEST` (400), `STATUS_FORBIDDEN` (403), `STATUS_NOT_FOUND` (404).
  - Views: `VIEW` (parameter name), `VIEW_DEFAULT` = `"home"`, `VIEW_404`, `VIEW_STATIC`, `VIEW_API`, `VIEW_FEATURE_USAGE`, `VIEW_TIME_SERIES`, `VIEW_AUDIT`.
  - Content types: `CONTENT_TYPE_HTML/TEXT/CSS/JS/JSON/FONT`.
  - Resources: `RESOURCE` = `"rsc"`, with `RESOURCE_CSS_PARAM`/`RESOURCE_CSS_FILE` (`dragonrider-embedded-css.dat`) and `RESOURCE_JS_PARAM`/`RESOURCE_JS_FILE` (`dragonrider-embedded-js.dat`).
  - Operations: `OP_*` strings such as `OP_IMPORT`, `OP_EXPORT`, `OP_CREATE_FEATURE` (`"create"`), `OP_EDIT_FEATURE` (`"update"`), `OP_RMV_FEATURE` (`"delete"`), `OP_TOGGLE_GROUP`, `OP_ADD_PERMISSION`.
  - Statically imported by `HomeBean` (`PIC_DISABLE`). The file is truncated, so its definition is not shown here.

## Gotchas

- `HomeBean(DragonRider)` dereferences `dragonrider.getVersion()` and `getStartTime()` without null checks. Pass a non-null instance.
- `nbFeature` and `nbGroup` are only set when the relic vault is non-null. `nbProperties` is only set when the property store is non-null. Otherwise they stay `0`.
- Store, security, monitoring, and caching fields default to `PIC_DISABLE` and are overwritten only when the matching service is present.
- Security name cleanup strips both `AuthorisationManager` and `AuthorizationManager` (British and American spellings), then lowercases.
- `HomeBean` getters return the value captured at construction. `uptime` does not update until `setUptime` is called again.
- `HomeBean` and `WebConstants` are not thread-safe by design; `HomeBean` is mutable with no synchronization.
- `Interval` has no validation: `endTime` may be less than `startTime`.
