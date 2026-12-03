# cache

Distributed cache layer for DragonRider features and properties, implemented on PHOENIXNEST (Jedis/Redis). Entries are stored as JSON strings with a TTL and are removed by key-prefix scans.

## Files

- `DragonRiderCacheManagerPhoenixNest.java`: implements `DRAGONRIDERCacheManager` on Redis via Jedis.
  - Constructors: `()` uses `new PhoenixNestConnection()`; `(PhoenixNestConnection)` wraps a given connection; `(String host, int port)` creates a connection from host and port.
  - `putFeature(Feature)` / `putProperty(Property<?>)`: `jedis.set` of `toJson()` under `KEY_FEATURE + uid` or `KEY_PROPERTY + name`, then `expire` with `getTimeToLive()`.
  - `evictFeature(String uid)` / `evictProperty(String name)`: validate the argument, then `del` the single key.
  - `clearFeatures()`: finds keys with `KEY_FEATURE + "*"` via `SCAN` and deletes them.
  - `clearProperties()`: `del(KEY_PROPERTY + "*")`. This relies on glob pattern delete, which the file's own comment says is not always supported.
  - `listCachedFeatureNames()`: returns the keys matching `KEY_FEATURE + "*"`.
  - `getCacheProviderName()`: returns `"PHOENIXNEST"`.
  - Uses `Util.assertNotNull` and `Util.assertParamHasLength`. Keys come from `PhoenixNestContants` (`KEY_FEATURE`, `KEY_PROPERTY`, `DEFAULT_TTL`). JSON comes from `FeatureJsonParser` and `PropertyJsonParser`.
  - Field `protected int timeToLive = DEFAULT_TTL`: the TTL in seconds applied on put.
- `package-info.java`: package Javadoc only; no code.

## Gotchas

- Each operation opens a Jedis connection from `getJedis()` and closes it in `finally`. Do not hold references across calls.
- `getKeys` uses `SCAN` with `ScanParams.match` in a cursor loop until the cursor returns `"0"`. Results may be partial if keys change during the scan.
- `evictProperty` calls `Util.assertParamHasLength` before its own null/empty check, so the `IllegalArgumentException` it throws comes from `Util` in practice.
- Entries expire through Redis TTL. Changing `timeToLive` affects only subsequent puts.
- `clearProperties()` uses `DEL` with a glob pattern, unlike `clearFeatures()`, which uses `SCAN`. Check the Redis behavior when debugging property clearing.
- The truncated part of `DragonRiderCacheManagerPhoenixNest.java` was not provided, so any methods after `putProperty` (including the rest of `getJedis()`) are not described here.
