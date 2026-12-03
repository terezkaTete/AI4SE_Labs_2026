# org

This folder is the top of the test source tree for the `dragon-rider-store-rune-coffer` module, under the package `org`. It contains no test classes of its own. All test code sits in the `dragonrider/` subfolder, which covers the rune coffer cache manager and property store.

## Important files

None directly in this folder.

## Subfolders

- `dragonrider/`: The root of the test package `org.dragonrider`. Go here for the cache and property store tests. Its subfolders `cache/` and `propertystore/` hold the actual test classes, and `dragonrider/AGENTS.md` describes them.

## Gotchas

- Do not add test classes directly under `org/`. Put new tests in the matching subpackage, such as `org/dragonrider/cache/` or `org/dragonrider/propertystore/`.
- Test base classes such as `AbstractCacheManagerJUnitTest` and `PropertyStoreTestSupport` live in other packages (`org.dragonrider.test.*`), not in this tree. Their inherited tests run from the subclasses in the subfolders.
- Providers are passed as class name strings (`RavenRoostCachingProvider`, `RICachingProvider`), not instances. Both provider classes must be on the test classpath, or the tests in both subfolders fail.
- The property store tests load `dragonrider.xml` from the classpath through `importPropertiesFromXmlFile`. A missing or invalid file fails those tests.
- Each cache and property store test class selects its own provider, so provider-specific failures usually affect one class rather than the whole tree.
