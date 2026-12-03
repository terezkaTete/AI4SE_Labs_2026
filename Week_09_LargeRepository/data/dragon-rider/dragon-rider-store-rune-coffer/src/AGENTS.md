# src

This folder is the `src` root of the `dragon-rider-store-rune-coffer` Maven module. It holds production sources under `main/` and test sources and fixtures under `test/`. It has no files of its own.

## Important files

None directly in this folder.

## Subfolders

- `main/`: The module's production sources. The Java source root is `main/java/`, and all code is under `main/java/org/`, which holds the `org.dragonrider` runecoffer store implementation. Look here when changing store behavior. See `main/AGENTS.md`, then `main/java/AGENTS.md`.
- `test/`: Test sources and fixtures. Java tests are in `test/java/`, and XML fixtures are in `test/resources/`. Look here when adding or debugging tests. See `test/AGENTS.md`.
  - `test/java/`: Java test sources. Cache and property store tests are under `test/java/org/dragonrider/`. See `test/java/AGENTS.md`.
  - `test/resources/`: XML fixtures (`dragon-rider.xml`, `raven-roost.xml`, `test-raven-roostProvider.xml`) loaded from the classpath. Look here when changing configuration fixtures. See `test/resources/AGENTS.md`.

## Gotchas

- Do not look for Java classes directly under `src/`. They live under `main/java/org/` or `test/java/org/`.
- Java package names map to folder paths under the source root. For example, `org.dragonrider.cache` is at `main/java/org/dragonrider/cache/`.
- The packages `org.dragonrider.core`, `org.dragonrider.property`, `org.dragonrider.exception`, and `org.dragonrider.utils` are not under this `src` tree. Find them in other modules when tracing these packages.
- Thread-safety, instantiation rules, and the `DragonRiderRuneCofferManager` no-arg constructor pitfall are documented in `main/java/org/dragonrider/AGENTS.md`.
- New Java tests belong in the matching subpackage under `test/java/org/dragonrider/`, not directly under `test/java/` or `test/java/org/`.
- Tests load fixtures from `test/resources/` at runtime. Renaming a feature uid, group name, role name, or fixture file breaks assertions in `test/java/`, so change both sides together.
- Cache tests need both `RavenRoostCachingProvider` and `RICachingProvider` on the test classpath. Each cache test class selects one provider by class name string.
- The base classes `AbstractCacheManagerJUnitTest` and `PropertyStoreTestSupport` live in `org.dragonrider.test.*`, outside this `src` tree. Their inherited tests run from the subclasses under `test/java/`.
