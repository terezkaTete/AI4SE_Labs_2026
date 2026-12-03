# main

Main (production) source tree of the `dragon-rider-store-raven-roost` module. This folder contains no files of its own. All code is under `java/`, which implements the DRAGONRIDER cache and store APIs on the RavenRoost cache library.

## Subfolders

- `java/`: Java source root (`src/main/java`) holding the `org.dragonrider` package. Look here for all production code. Read `java/AGENTS.md` next, then `java/org/AGENTS.md` and its subfolder files for `cache/`, `ravenroost/`, and `store/`.

## Key points for debugging and configuration

- No DI container is used. Most classes are created with `new`. `FeatureCacheProviderRavenRoost` is the exception: its no-arg constructor is documented as intended for IoC.
- Each `DragonRiderRavenRoostWrapper` creates its own RavenRoost `CacheManager`, so avoid creating several per JVM unless intended.
- Wrapper config precedence: a `Configuration` object, then an XML `InputStream`, then `ravenroost.xml` on the classpath. Config is read on the first cache access. The XML-name constructor throws `IllegalArgumentException` immediately if the resource is missing.
- Lazy initialization is inconsistent. `DragonRiderRavenRoostWrapper` getters are unsynchronized, while `FeatureCacheProviderRavenRoost.initializeCache()` is `synchronized`.
- Caches are in-memory and per node. Store changes do not refresh them, and the cache never loads data itself. Application code must check the cache first and fall back to the store on a miss.
- Cached values are `Element` objects. Reading them as the wrong type (not `Feature` or `Property<?>`) causes a `ClassCastException`.
- `enable`, `disable`, `grantRoleOnFeature`, and `removeRoleFromFeature` in `RelicVaultRavenRoost` are not synchronized.
- `readGroup` throws `GroupNotFoundException` when nothing matches instead of returning an empty map.
- `EventRepositoryRavenRoost` is a stub (`saveEvent` returns `false`, reads return `null`). Do not use it for audit persistence.
- Cache-name constants are duplicated in `DRAGONRIDERRavenRoostConstants` and `DragonRiderRavenRoostWrapper`. Keep them in sync.
- The TTL and TTI defaults (120) are declared but not applied by the code shown.
