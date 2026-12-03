# resources

Test resources for the dragon-rider-core test suite. Holds sample XML configuration files that define features, feature groups, custom properties, security roles, and a raven-roost cache setup, used as fixtures when tests load dragon-rider configuration.

## Important files

- `dragon-rider.xml` - Full sample dragon-rider configuration (schema `http://www.dragon-rider.org/schema/dragon-rider`, validated against `../../main/resources/dragon-rider-1.4.0.xsd`).
  - `<feature uid="..." enable="..." description="...">` - feature definitions: `AwesomeFeature`, `first`, `second`, `forth`, `third`. `second` is disabled; `forth` and `third` sit in `GRP1`, `second` in `GRP0`.
  - `<feature-group name="...">` - groups features: `GRP0`, `GRP1`.
  - `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">` with `<param name="expression" value="third | second"/>` - expression-based flip strategy on `forth`.
  - `<security><role name="..."/></security>` - roles `USER`, `ADMINISTRATOR`, `BETA-TESTER`.
  - `<custom-properties>` on feature `first` - typed properties (`PropertyInt`, `PropertyLogLevel`, implicit string/double/boolean/list values such as `12,13,14`) and properties with `<fixedValues><value>` lists (`digitValue`, `regionIdentifier`).
  - `<properties>` (top level) - global properties `a` through `g`, including `a` with fixed values and `g` typed as `PropertyLogLevel`.
- `raven-roost.xml` - Raven Roost cache configuration (`<raven-roost name="config">`, schema `http://raven-roost.org/raven-roost.xsd`, module `dragon-rider-cache-raven-roost`).
  - `<defaultCache>` - memory-bounded LRU cache: `maxElementsInMemory`, `timeToLiveSeconds="120"`, `overflowToDisk="false"`, `diskPersistent="false"`.
  - `<cache name="BigMemory">` - off-heap cache: `maxBytesLocalHeap="512M"`, `maxBytesLocalOffHeap="32G"`, `copyOnRead="true"`, `eternal="true"`, `statistics="true"`.
- `test-raven-roostProvider.xml` - Minimal dragon-rider feature configuration (features and groups only, no top-level properties or custom properties). Mirrors the feature section of `dragon-rider.xml`; intended for tests that exercise the cache provider or feature loading without the full property set.

## Gotchas

- These files are loaded by tests, not by production code. Changing a feature uid, group name, or role name breaks assertions elsewhere in the test suite.
- `dragon-rider.xml` references the XSD via a relative path (`../../main/resources/dragon-rider-1.4.0.xsd`). Resolve it relative to this folder, and keep the path valid if the file is moved.
- Fixed-value lists contain duplicates (`EAST` three times in `a`, `EAST` twice in `regionIdentifier`). Tests that check fixed-value uniqueness must account for this.
- `type` on a `<property>` is optional. Without it, the value is treated as an untyped literal (`12.5`, `true`, `hello`).
- The `raven-roost.xml` `<cache>` sets `eternal="true"` while `timeToLiveSeconds` is inherited from `defaultCache` only for caches that do not override it; `BigMemory` does not declare a TTL.
- License headers in the files reference `dragon-rider-core` and `dragon-rider-cache-raven-roost`; keep them intact.
