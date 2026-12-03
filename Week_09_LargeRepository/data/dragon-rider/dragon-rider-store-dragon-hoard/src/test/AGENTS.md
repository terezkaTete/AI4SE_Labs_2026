# test

Test source and resources for the `dragon-rider-store-dragon-hoard` module, split into Java test code and test fixtures. This folder has no files of its own. Look in the subfolders below.

## Subfolders

- `java/`: Root of the Java test source tree, in package `org.dragonrider`. Holds no test classes directly. Look here for DragonHoard store and relic vault tests. See `java/AGENTS.md`.
- `resources/`: Test fixtures, including `dragon-rider.xml`, a sample feature configuration validated against `dragon-rider-1.2.0.xsd`. Look here when a test needs feature, group, flip-strategy or role data. See `resources/AGENTS.md`.

## Gotchas

- Running tests under `java/` or `java/org/` gives no signal about the DragonHoard stores, because no active test classes are reachable from there.
- The store tests under `java/org/dragonrider/dragonhoard/store/` are disabled. `PropertyStoreDragonHoardTest` has a class-level `@Ignore`, and the setup in the other two store test classes is inside block comments. Re-enabling them needs Testcontainers imports and a `dragonhoard:latest` container on port `5984`, with `DRAGONHOARD_USER` and `DRAGONHOARD_PASSWORD` set to `dragonrider`.
- `RelicVaultDragonHoardTest` expects a `test-dragonrider-features.xml` resource, which is not in this folder tree.
- `resources/dragon-rider.xml` is a shared fixture. Changing it affects every test that loads it, and its `uid` values are referenced by flip expressions such as the one in `forth`.
