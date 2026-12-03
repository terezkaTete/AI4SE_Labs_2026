# java

Java source root (`src/main/java`) of the `dragon-rider-store-raven-roost` module. This folder holds no classes itself. All code is under `org/`, in the `org.dragonrider` package, which implements the DRAGONRIDER cache and store APIs on top of the RavenRoost cache library (`net.sf.ravenroost`).

## Files

- None directly in this folder.

## Subfolders

- `org/`: Top-level package path. Contains `org.dragonrider` with the cache, RavenRoost wrapper, and store classes. Read `org/AGENTS.md` first, and its own AGENTS.md files for `cache/`, `ravenroost/`, and `store/`.

## Gotchas

- Nothing is wired by a DI container. Create classes with `new`. The exception is `FeatureCacheProviderRavenRoost`, whose no-arg constructor is documented as intended for IoC.
- Each `DragonRiderRavenRoostWrapper` builds its own RavenRoost `CacheManager`. Avoid creating several per JVM unless intended.
- Wrapper config precedence: a `Configuration` object, then an XML `InputStream`, then `ravenroost.xml` on the classpath. Config is read on the first cache access. The XML-name constructor instead throws `IllegalArgumentException` immediately if the resource is missing.
- Lazy initialization is inconsistent. `DragonRiderRavenRoostWrapper` getters are unsynchronized, so concurrent first calls may create the manager or caches more than once. `FeatureCacheProviderRavenRoost.initializeCache()` is `synchronized`.
- Caches are in-memory and per node. Store changes do not refresh them, so do not pair them with an external database in a cluster. The cache never loads data itself. Application code must check the cache first and fall back to the store on a miss.
- Values are stored as `Element` objects and read back by casting to `Feature` or `Property<?>`. A wrong type causes a `ClassCastException`.
- `enable`, `disable`, `grantRoleOnFeature`, and `removeRoleFromFeature` in `RelicVaultRavenRoost` are read-modify-write operations and are not synchronized.
- `readGroup` throws `GroupNotFoundException` when nothing matches, instead of returning an empty map.
- `EventRepositoryRavenRoost` is a stub: `saveEvent` returns `false` and the read methods return `null`. Do not use it for audit persistence.
- Cache-name constants are duplicated in `DRAGONRIDERRavenRoostConstants` and `DragonRiderRavenRoostWrapper`. Keep them in sync.
- The TTL and TTI defaults (120) are declared but not applied by the code shown.
- Some license headers and `package-info.java` files name the wrong module (for example `dragonrider-cache-ravenroost` instead of `dragonrider-core`). This does not affect behavior.
