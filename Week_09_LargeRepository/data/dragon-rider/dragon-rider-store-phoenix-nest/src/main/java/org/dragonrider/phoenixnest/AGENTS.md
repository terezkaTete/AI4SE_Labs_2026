# phoenixnest

Java package for the PhoenixNest (Redis-backed) connection layer of the dragon-rider store. It holds the Jedis connection settings and pool handling, plus shared key-prefix constants.

## Important files

- `PhoenixNestConnection.java`: Holds Redis/Jedis connection settings and lazily creates the pool.
  - Fields (protected, defaults): `phoenixnestHost` (`Protocol.DEFAULT_HOST`), `redisport` (`Protocol.DEFAULT_PORT`), `phoenixnestPassword` (null), `phoenixnestSsl` (false), `phoenixnestPoolMaxTotal` (8), `phoenixnestPoolTimeout` (`Protocol.DEFAULT_TIMEOUT`), `jedisPool` (`Pool<Jedis>`).
  - Constructors: `()`, `(Pool<Jedis>)`, `(host, port)`, `(host, port, password)`, `(host, port, password, ssl)`.
  - `getJedis()`: if no pool exists, creates a `JedisPool` from `JedisPoolConfig` using host, port, timeout, password and SSL flag; returns `jedisPool.getResource()`. Caller must close the returned `Jedis`.
  - `destroyPool()`: destroys the pool if present; intended for test cleanup.
  - Getters/setters for host, port, password (`setPhoenixNestPassword` and the deprecated `getPhoenixNestPassword`), pool max total and timeout.
  - Uses Jedis classes: `JedisPool`, `JedisSentinelPool`, `JedisPoolConfig`, `Protocol`, `util.Pool`.
- `PhoenixNestContants.java`: Public static final constants (private constructor, not instantiable).
  - Key prefixes: `KEY_FEATURE_MAP` / `KEY_FEATURE` (`DRAGONRIDER_FEATURE_`), `KEY_PROPERTY_MAP` / `KEY_PROPERTY` (`DRAGONRIDER_PROPERTY_`), `KEY_EVENT` (`DRAGONRIDER_EVENT_`), `KEY_EVENT_AUDIT` (`AUDITRAIL`).
  - `DEFAULT_TTL` (900000000, a non-final `int`).
- `package-info.java`: Package Javadoc only ("Specialized objects relative to PhoenixNest implementation"). No code.

## Gotchas

- The pool is created lazily in `getJedis()`, not in a constructor. Constructors that take a host/port do not open connections. The pool is created only on the first `getJedis()` call when no `Pool` was injected.
- `getJedis()` is not synchronized; concurrent first calls can race and create more than one pool.
- The `JedisPool` created by `getJedis()` uses `JedisPoolConfig` defaults; `phoenixnestPoolMaxTotal` is not applied to it.
- `PhoenixNestConnection` fields are `protected` and set through constructors or setters. Changing host, port or password after the pool exists has no effect on it.
- `jedisPool` is typed `Pool<Jedis>`, so both `JedisPool` and `JedisSentinelPool` can be injected. The Sentinel path is not configured in this class.
- Password and SSL are only applied when the pool is created by `getJedis()`.
- Dependencies: `redis.clients.jedis` (Jedis client). Key constants are consumed by other dragon-rider modules.

## Subfolders

(none)
