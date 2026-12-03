# java

Root of the Java test source tree for the `dragon-rider-store-rune-coffer` module. This folder holds no test classes itself. All test code lives under the package path `org/`, and the cache and property store tests are under `org/dragonrider/`.

## Important files

None directly in this folder.

## Subfolders

- `org/`: The top of the `org` package. It contains no test classes. Go to `org/dragonrider/` for the tests, and see `org/AGENTS.md` for details.

## Gotchas

- Do not add test classes directly under `java/` or `org/`. Put new tests in the matching subpackage, such as `org/dragonrider/cache/` or `org/dragonrider/propertystore/`.
- Test base classes such as `AbstractCacheManagerJUnitTest` and `PropertyStoreTestSupport` live in `org.dragonrider.test.*`, outside this tree. Their inherited tests run from the subclasses in the subfolders.
- Cache providers are passed as class name strings (`RavenRoostCachingProvider`, `RICachingProvider`), not instances. Both provider classes must be on the test classpath, or the tests in both subfolders fail.
- Property store tests load `dragonrider.xml` from the classpath through `importPropertiesFromXmlFile`. A missing or invalid file fails those tests.
- Each cache and property store test class selects its own provider, so provider-specific failures usually affect one class rather than the whole tree.
