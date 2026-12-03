# dragonrider

This folder is the root of the test package `org.dragonrider` in the `dragon-rider-store-rune-coffer` module. It has no test sources of its own; the tests live in the subfolders `cache/` and `propertystore/`, which exercise the rune coffer cache manager and property store through JSR-107 caching providers.

## Important files

None directly in this folder.

## Subfolders

- `cache/`: Tests for `DragonRiderRuneCofferManager`, the cache manager. Each class binds the manager to one provider by class name. Look here for cache manager behavior and provider setup.
- `propertystore/`: Tests for `PropertyStoreRuneCoffer`, the property store (exist, create, read). Look here for property store behavior and the `dragonrider.xml` test configuration.

## Gotchas

- Providers are passed by class name strings (`RavenRoostCachingProvider`, `RICachingProvider`), not instances. Both provider classes must be on the test classpath, or the tests in both subfolders fail.
- The property store tests load `dragonrider.xml` from the classpath through `importPropertiesFromXmlFile`. A missing or invalid file fails those tests.
- The cache and property store test classes each choose a provider per class, so provider-specific failures usually show up in one class, not the whole folder.
- Test base classes such as `AbstractCacheManagerJUnitTest` and `PropertyStoreTestSupport` are in other packages (`org.dragonrider.test.*`), not in this folder. Their inherited tests run from the subclasses listed in the subfolder files.
