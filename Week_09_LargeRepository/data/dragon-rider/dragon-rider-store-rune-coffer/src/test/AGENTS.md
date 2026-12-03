# test

Test source root for the `dragon-rider-store-rune-coffer` module. This folder has no files of its own. It separates the Java test code in `java/` from the XML fixtures in `resources/`.

## Important files

None directly in this folder.

## Subfolders

- `java/`: Java test sources. Cache and property store tests are under `java/org/dragonrider/`. Look here when adding or debugging tests. See `java/AGENTS.md`.
- `resources/`: XML fixtures (`dragon-rider.xml`, `raven-roost.xml`, `test-raven-roostProvider.xml`) that tests load from the classpath. Look here when changing configuration fixtures. See `resources/AGENTS.md`.

## Gotchas

- Put new Java tests in the matching subpackage under `java/org/dragonrider/`, not directly under `java/` or `java/org/`.
- Tests load the fixtures in `resources/` at runtime. Renaming a feature uid, group name, role name, or fixture file breaks assertions in `java/`, so change both sides together.
- Cache tests need both `RavenRoostCachingProvider` and `RICachingProvider` on the test classpath. Each cache test class selects one provider by class name string.
- The base classes `AbstractCacheManagerJUnitTest` and `PropertyStoreTestSupport` live in `org.dragonrider.test.*`, outside this tree. Their inherited tests run from the subclasses here.
