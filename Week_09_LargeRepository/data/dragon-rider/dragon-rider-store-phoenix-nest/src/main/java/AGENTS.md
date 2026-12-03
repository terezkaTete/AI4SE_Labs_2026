# java

This is the Java source root (`src/main/java`) of the `dragon-rider-store-phoenix-nest` module. It contains no Java files directly. All code is under `org/`, in package `org.dragonrider`, which implements a Redis (Jedis) connection, cache, and store for PhoenixNest.

## Subfolders

- `org/`: Package root with no Java files of its own. Go to `org/dragonrider/` for the implementation. Read `org/AGENTS.md` first.
  - `org/dragonrider/phoenixnest/`: Shared connection layer (`PhoenixNestConnection`, `PhoenixNestContants`). Look here for Jedis settings, `getJedis()`, pool handling, key prefixes, and `DEFAULT_TTL`.
  - `org/dragonrider/cache/`: Redis-backed cache for features and properties (`DRAGONRIDERCacheManagerPhoenixNest`). Look here for TTL, eviction, and prefix-scan clearing.
  - `org/dragonrider/store/`: Persistence for audit events, properties, and relics (`EventRepositoryPhoenixNest`, `PropertyStorePhoenixNest`, `RelicVaultPhoenixNest`). Look here for storage layout, exceptions, and XML import.

## Gotchas

- Constructors do not connect. `PhoenixNestConnection` creates the Jedis pool lazily on the first `getJedis()` call. That method is not synchronized, so concurrent first calls can create more than one pool.
- Host, port, password, and SSL settings take effect only when the pool is created. Changing them later does not affect an existing pool.
- `PhoenixNestConnection.getJedis()` does not apply `phoenixnestPoolMaxTotal` to the pool it creates.
- Operations in `cache/` and `store/` get a `Jedis` from `getJedis()` and close it in `finally`. Do not hold Jedis references across calls.
- Key prefixes in `PhoenixNestContants` are shared by cache clearing and store reads. Changing a prefix affects both packages.
- The PhoenixNest store is schema-free. `createSchema()` in `store/` is a no-op, and unknown JSON properties are ignored on read.
- Concurrency gaps: `RelicVaultPhoenixNest.enable` and `disable` are unlocked read-modify-write sequences. `EventRepositoryPhoenixNest` uses a static `SimpleDateFormat`, which is not thread-safe.
- In `cache/`, `clearProperties()` uses `DEL` with a glob pattern, while `clearFeatures()` uses `SCAN`. Check Redis behavior when debugging property clearing.
- Read the AGENTS.md in each subfolder before changing its code.
