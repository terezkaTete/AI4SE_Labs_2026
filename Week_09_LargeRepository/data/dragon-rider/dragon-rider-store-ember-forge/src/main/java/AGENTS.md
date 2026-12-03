# java

Source root (`src/main/java`) of the `dragon-rider-store-ember-forge` module. It holds no Java files directly. All source code is under the `org/` folder, in the `org.dragonrider` package tree.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Top-level package folder. Holds no Java files directly. Contains `dragonrider/`, which has the EmberForge integration (`DragonRiderCacheManagerEmberForge`, the `runecoffer/` JCache adapters, and the `store/` RuneCoffer stores). Look here for any EmberForge, cache, or store work. See `org/AGENTS.md` and `org/dragonrider/AGENTS.md` for details.

## Gotchas

- Put new classes in the package that matches their purpose. EmberForge code belongs in `org/dragonrider/emberforge/` or its subfolders, not in `org/` or `org/dragonrider/`.
- `DragonRiderCacheManagerEmberForge` constructors behave differently. The `EmberForge` constructor wraps an existing instance. The no-arg, `String`, and `EmberForgeConfiguration` constructors start EmberForge through `Ignition`.
- Passing `null` as the EmberForge instance throws `IllegalStateException`.
- Thread-safety is not defined in the documented folders (`org/` and its subfolders).
