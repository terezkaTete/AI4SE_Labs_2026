# dragonrider

This is the root package `org.dragonrider` of the PhoenixNest store module. It has no classes of its own; the implementation lives in three subpackages that share the PhoenixNest (Redis/Jedis) connection and key-prefix constants.

## Subfolders

- `phoenixnest/`: Shared connection layer. Look here for `PhoenixNestConnection` (Jedis settings, `getJedis()`, pool handling) and `PhoenixNestContants` (key prefixes, `DEFAULT_TTL`).
- `cache/`: Redis-backed cache for features and properties (`DRAGONRIDERCacheManagerPhoenixNest`). Look here for TTL, eviction, and prefix-scan clearing behavior.
- `store/`: Persistence implementations for audit events, properties, and relics (`EventRepositoryPhoenixNest`, `PropertyStorePhoenixNest`, `RelicVaultPhoenixNest`). Look here for storage layout, exceptions, and XML import.

## Gotchas

- Constructors do not connect. The Jedis pool is created lazily on the first `getJedis()` call in `PhoenixNestConnection`, and that method is not synchronized, so concurrent first calls can create more than one pool.
- Host, port, password, and SSL take effect only when `getJedis()` creates the pool. Changing them later has no effect on an existing pool.
- `PhoenixNestConnection.getJedis()` does not apply `phoenixnestPoolMaxTotal` to the pool it creates.
- Every operation in `cache/` and `store/` obtains a `Jedis` from `getJedis()` and closes it in `finally`. Do not hold Jedis references across calls.
- Key prefixes in `PhoenixNestContants` are shared. Cache clearing and store reads both depend on them, so changing a prefix affects both packages.
- `PhoenixNest` is schema-free. `createSchema()` in `store/` is a no-op, and unknown JSON properties are ignored on read.
- Concurrency gaps: `RelicVaultPhoenixNest.enable`/`disable` are unlocked read-modify-write sequences. `EventRepositoryPhoenixNest` uses a static `SimpleDateFormat`, which is not thread-safe.
- `cache/`'s `clearProperties()` uses `DEL` with a glob pattern, while `clearFeatures()` uses `SCAN`. Check Redis behavior when debugging property clearing.
- Read the AGENTS.md in each subfolder before changing its code.
