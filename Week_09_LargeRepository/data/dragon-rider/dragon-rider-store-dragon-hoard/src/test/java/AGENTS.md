# java

Root of the Java test source tree for the `dragon-rider-store-dragon-hoard` module. It contains no test classes directly; all test code lives under `org/`, in the `org.dragonrider` package.

## Files

None directly in this folder.

## Subfolders

- `org/`: Root package path (`org/`) that holds no test classes. It leads to `org/dragonrider/`, which contains the DragonHoard tests. See `org/AGENTS.md`.

## Gotchas

- Running tests from this folder or from `org/` gives no signal about the DragonHoard stores, because no active test classes are reachable from here.
- The DragonHoard store tests under `org/dragonrider/dragonhoard/store/` are disabled. `PropertyStoreDragonHoardTest` is annotated `@Ignore` at class level, and the setup in the other two store test classes is inside block comments.
- Re-enabling those store tests requires Testcontainers imports and a `dragonhoard:latest` container on port `5984`. Set `DRAGONHOARD_USER` and `DRAGONHOARD_PASSWORD` to `dragonrider`.
- `RelicVaultDragonHoardTest` expects a `test-dragonrider-features.xml` resource. That resource is not in this folder tree.
