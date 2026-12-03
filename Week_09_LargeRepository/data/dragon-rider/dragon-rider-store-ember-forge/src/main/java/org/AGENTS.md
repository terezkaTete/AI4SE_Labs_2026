# org

Top-level package folder (`org`) of the `dragon-rider-store-ember-forge` module under `src/main/java`. It holds no Java files directly. All code sits under the `org.dragonrider` package.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Root package `org.dragonrider`. Holds no classes directly. Contains `emberforge/`, which has the EmberForge integration (`DragonRiderCacheManagerEmberForge`, the `runecoffer/` JCache adapters, and the `store/` RuneCoffer stores). Look here for any EmberForge, cache, or store work. See `dragonrider/AGENTS.md` for details.

## Gotchas

- Put new classes in the package that matches their purpose. EmberForge code belongs in `dragonrider/emberforge/` or its subfolders, not in `org/` or `org/dragonrider/`.
- `DragonRiderCacheManagerEmberForge` constructors behave differently:
  - The `EmberForge` constructor wraps an existing instance.
  - The no-arg, `String`, and `EmberForgeConfiguration` constructors start EmberForge through `Ignition`.
- Passing `null` as the EmberForge instance throws `IllegalStateException`.
- Thread-safety is not defined in this folder or its subfolders.
