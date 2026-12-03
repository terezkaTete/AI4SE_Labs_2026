# java

This is the Java source root (`src/main/java`) of the `dragon-rider-citadel-watch` module. It contains no source files itself. All code sits under the `org/` package tree, which provides the CITADELWATCH feature-management code.

## Files

- None directly in this folder.

## Subfolders

- `org/`: The `org` package root. It contains only the `dragonrider/` package, which holds the CITADELWATCH code. Look here for any class under `org.dragonrider`. See `org/AGENTS.md`, then `org/dragonrider/AGENTS.md` and `org/dragonrider/citadelwatch/AGENTS.md`.

## Gotchas

- Start debugging in `org/dragonrider/citadelwatch/`. The `org/` level has no behavior of its own.
- `DragonRider` is referenced from `org.dragonrider`, but no source file for it exists in `org/` or `org/dragonrider/`.
- `citadelwatch/` has known runtime issues. Per `org/AGENTS.md`, `RelicVaultMBeanSpring.internalStore` is never assigned, so its operations throw `NullPointerException`. Read `org/dragonrider/citadelwatch/AGENTS.md` before debugging those operations.
