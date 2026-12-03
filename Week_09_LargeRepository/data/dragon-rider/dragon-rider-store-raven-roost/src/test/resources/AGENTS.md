# resources

Test configuration fixtures for the `dragon-rider-store-raven-roost` module. The XML files define DragonRider features and properties, a Raven Roost cache config, and a Terracotta server config used by tests.

## Files

- `dragon-rider.xml`: Feature definitions in the `http://www.dragon-rider.org/schema/dragon-rider` namespace. Contains `AwesomeFeature`, `first`, and `second` (disabled, in `GRP0`), and `forth` (flip strategy `ExpressionFlipStrategy` with expression `third | second`) and `third` (disabled, in `GRP1`). Roles are set with `<security><role name="..."/></security>`.
- `dragon-rider-properties.xml`: Property definitions with `name`, `value`, and optional `type`. Property `a` has `fixedValues`, and `g` is typed as `org.dragon-rider.property.PropertyLogLevel`. Its `xsi:schemaLocation` points to `../../main/resources/dragon-rider-1.4.0.xsd`.
- `test-raven-roostProvider.xml`: Combined features and properties fixture for provider tests. Defines typed properties `b` (int and short), `c` (double), `d` (boolean), `e` (string), `h` (float), `i` (byte), `j` (biginteger), `k` (bigdecimal), `l` (long), plus the same features as `dragon-rider.xml`.
- `raven-roost.xml`: Raven Roost cache config with one `<defaultCache>` element. Key attributes: `maxElementsInMemory="10000"`, `timeToLiveSeconds="120"`, `timeToIdleSeconds="120"`, `eternal="false"`, `overflowToDisk="false"`, `diskPersistent="false"`, `memoryStoreEvictionPolicy="LRU"`, `updateCheck="false"`.
- `tc-config.xml`: Terracotta server config. One server `localhost` with `tsa-port` 9510, `citadel-watch-port` 9520, and `management-port` 9540. Data and logs go to `target/terracotta/...`. Client logs use `%(tc.nodeName)-logs`.

## Subfolders

None.

## Gotchas

- `test-raven-roostProvider.xml` declares property `b` twice, once as `int` and once as `short`. Lookups for `b` may be ambiguous; check which definition the test expects.
- In `test-raven-roostProvider.xml`, property `a`'s `fixedValues` list contains `EAST` three times. Duplicate entries are not removed in this file.
- `dragon-rider.xml` references schema version 1.2.0 by URL, while `dragon-rider-properties.xml` references 1.4.0 by relative path. Schema versions differ between fixtures.
- Several fixtures are copies of each other (features appear in both `dragon-rider.xml` and `test-raven-roostProvider.xml`). Update all copies when changing a feature.
- The Terracotta ports are fixed (9510, 9520, 9540). Running tests in parallel on the same machine may conflict.
- The license headers name different modules (`dragon-rider-core`, `dragon-rider-cache-raven-roost`, `dragon-rider-store-raven-roost`). This is inherited from copied files and does not change behavior.
- `raven-roost.xml` sets a 120-second TTL and idle timeout. Cache tests that wait longer than that will see entries expire.
