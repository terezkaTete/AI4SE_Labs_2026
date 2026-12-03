# dragonrider

Root package `org.dragonrider` of the `dragon-rider-store-ember-forge` module. It holds no classes directly. The EmberForge integration lives in the `emberforge` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `emberforge/`: The EmberForge integration. Contains `DragonRiderCacheManagerEmberForge`, which connects DRAGONRIDER's cache layer to an EmberForge instance, plus the `runecoffer/` (JCache adapters) and `store/` (EmberForge-backed RuneCoffer stores) subfolders. Look here for any EmberForge, cache, or store work. See `emberforge/AGENTS.md` for the class details.

## Gotchas

- Do not add EmberForge classes at this level. Put them in `emberforge/` or its subfolders.
- Constructor behavior matters. Only the `EmberForge` constructor of `DragonRiderCacheManagerEmberForge` wraps an existing instance. The no-arg, `String`, and `EmberForgeConfiguration` constructors start EmberForge through `Ignition`.
- Passing `null` as the EmberForge instance throws `IllegalStateException`.
- Thread-safety is not defined in this folder or its subfolder.
