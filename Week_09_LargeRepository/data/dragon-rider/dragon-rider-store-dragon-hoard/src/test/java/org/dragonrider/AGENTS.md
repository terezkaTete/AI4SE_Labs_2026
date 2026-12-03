# dragonrider

Test sources for the `org.dragonrider` package in the `dragon-rider-store-dragon-hoard` module. This folder has no test classes of its own; its only content is the `dragonhoard/` subfolder.

## Files

None directly in this folder.

## Subfolders

- `dragonhoard/`: Test sources under `org.dragonrider.dragonhoard`, containing only the currently disabled DragonHoard store tests in `store/`. Look here for DragonHoard store test work. See `dragonhoard/AGENTS.md` for details.

## Gotchas

- This folder runs no tests itself. A passing `mvn test` here does not show that the DragonHoard stores work.
- The DragonHoard store tests under `dragonhoard/store/` are disabled: `PropertyStoreDragonHoardTest` is `@Ignore`d at class level, and the setup in the other two classes is inside block comments.
- Re-enabling that setup needs Testcontainers imports and a `dragonhoard:latest` container on port `5984` with `DRAGONHOARD_USER` and `DRAGONHOARD_PASSWORD` set to `dragonrider`.
- `RelicVaultDragonHoardTest` expects a `test-dragonrider-features.xml` resource, which is not in this folder tree.
