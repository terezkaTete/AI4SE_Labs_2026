# src

Source tree of the `dragon-rider-store-raven-roost` module. It implements the DRAGONRIDER cache and store APIs on the RavenRoost cache library, and holds the matching tests and fixtures. No files live directly in this folder; all content is in the subfolders below.

## Subfolders

- `main/`: Production sources (`main/java/org/dragonrider/`), including the cache, RavenRoost, and store code. Look here for any implementation change. Read `main/AGENTS.md` next.
- `test/`: Test sources (`test/java/`) and XML fixtures (`test/resources/`). Look here when writing or running tests. Read `test/AGENTS.md` next.

## Key points

- Place production code under `main/java/org/dragonrider/` and test classes under `test/java/org/dragonrider/`. Place fixtures under `test/resources/`.
- No DI container is used. Most classes are created with `new`. `FeatureCacheProviderRavenRoost` is the exception: its no-arg constructor is documented for IoC.
- Each `DragonRiderRavenRoostWrapper` creates its own RavenRoost `CacheManager`. Avoid creating several per JVM unless intended.
- `DragonRiderRavenRoostWrapper` config precedence: a `Configuration` object, then an XML `InputStream`, then `ravenroost.xml` on the classpath. Config is read on the first cache access. The XML-name constructor throws `IllegalArgumentException` immediately if the resource is missing.
- Lazy initialization is inconsistent. Wrapper getters are unsynchronized, while `FeatureCacheProviderRavenRoost.initializeCache()` is `synchronized`.
- Caches are in-memory and per node. Store changes do not refresh them, and the cache never loads data itself. Application code must check the cache first and fall back to the store on a miss.
- Cached values are `Element` objects. Reading them as the wrong type (not `Feature` or `Property<?>`) causes a `ClassCastException`.
- `enable`, `disable`, `grantRoleOnFeature`, and `removeRoleFromFeature` in `RelicVaultRavenRoost` are not synchronized.
- `readGroup` throws `GroupNotFoundException` when nothing matches instead of returning an empty map.
- `EventRepositoryRavenRoost` is a stub (`saveEvent` returns `false`, reads return `null`). Do not use it for audit persistence.
- Cache-name constants are duplicated in `DRAGONRIDERRavenRoostConstants` and `DragonRiderRavenRoostWrapper`. Keep them in sync.
- The TTL and TTI defaults (120) are declared but not applied by the code shown.
- The Terracotta ports in `test/resources/tc-config.xml` are fixed (9510, 9520, 9540). Parallel test runs on one machine can conflict.
