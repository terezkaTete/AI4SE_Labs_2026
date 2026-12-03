# org

Root of the test source tree for the `dragon-rider-store-dragon-hoard` module under `src/test/java/org`. It holds no test classes itself; all test code sits in the `org.dragonrider` package beneath it.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: Test sources for `org.dragonrider`, which contains only the `dragonhoard/` subfolder. Look here to find the DragonHoard tests. See `dragonrider/AGENTS.md` for details.

## Gotchas

- This folder has no test classes of its own, so running tests from here gives no signal about the DragonHoard stores.
- The DragonHoard store tests under `dragonrider/dragonhoard/store/` are disabled. `PropertyStoreDragonHoardTest` is annotated `@Ignore` at class level, and the setup in the other two store test classes is inside block comments.
- Re-enabling those tests needs Testcontainers imports and a `dragonhoard:latest` container on port `5984`, with `DRAGONHOARD_USER` and `DRAGONHOARD_PASSWORD` both set to `dragonrider`.
- `RelicVaultDragonHoardTest` expects a `test-dragonrider-features.xml` resource, which is not in this folder tree.
