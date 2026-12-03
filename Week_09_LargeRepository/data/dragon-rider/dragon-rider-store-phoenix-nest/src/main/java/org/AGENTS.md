# org

This folder is the `org` package root of the PhoenixNest store module and contains no Java files of its own. All implementation code lives under `dragonrider/` (package `org.dragonrider`), which holds the Redis/Jedis connection, cache, and store classes.

## Subfolders

- `dragonrider/`: The full `org.dragonrider` implementation, split into three subpackages. Read its AGENTS.md before working below it.
  - `dragonrider/phoenixnest/`: Shared connection layer. Look here for `PhoenixNestConnection` (Jedis settings, `getJedis()`, pool handling) and `PhoenixNestContants` (key prefixes, `DEFAULT_TTL`).
  - `dragonrider/cache/`: Redis-backed cache for features and properties (`DRAGONRIDERCacheManagerPhoenixNest`). Look here for TTL, eviction, and prefix-scan clearing.
  - `dragonrider/store/`: Persistence for audit events, properties, and relics (`EventRepositoryPhoenixNest`, `PropertyStorePhoenixNest`, `RelicVaultPhoenixNest`). Look here for storage layout, exceptions, and XML import.

## Gotchas

- Constructors do not connect. `PhoenixNestConnection` creates the Jedis pool lazily on the first `getJedis()` call. That method is not synchronized, so concurrent first calls can create more than one pool.
- Host, port, password, and SSL settings take effect only when the pool is created. Changing them later does not affect an existing pool.
- `PhoenixNestConnection.getJedis()` does not apply `phoenixnestPoolMaxTotal` to the pool it creates.
- Every operation in `cache/` and `store/` gets a `Jedis` from `getJedis()` and closes it in `finally`. Do not hold Jedis references across calls.
- Key prefixes in `PhoenixNestContants` are shared. Cache clearing and store reads both depend on them, so changing a prefix affects both packages.
- The PhoenixNest store is schema-free. `createSchema()` in `store/` is a no-op, and unknown JSON properties are ignored on read.
- Concurrency gaps: `RelicVaultPhoenixNest.enable` and `disable` are unlocked read-modify-write sequences. `EventRepositoryPhoenixNest` uses a static `SimpleDateFormat`, which is not thread-safe.
- In `cache/`, `clearProperties()` uses `DEL` with a glob pattern, while `clearFeatures()` uses `SCAN`. Check Redis behavior when debugging property clearing.
- Read the AGENTS.md in each subfolder before changing its code.
